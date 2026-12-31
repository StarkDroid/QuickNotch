#import <Foundation/Foundation.h>
#import <AppKit/AppKit.h>
#import <QuartzCore/QuartzCore.h>
#import <CoreGraphics/CoreGraphics.h>
#import <UserNotifications/UserNotifications.h>


static void runOnMainSync(void (^block)(void)) {
    if ([NSThread isMainThread]) {
        block();
    } else {
        dispatch_sync(dispatch_get_main_queue(), block);
    }
}

int quicknotch_window_responds(void *nsWindow) {
    if (nsWindow == NULL) {
        return 0;
    }
    return [(__bridge NSWindow *)nsWindow respondsToSelector:@selector(setIgnoresMouseEvents:)] ? 1 : 0;
}

void quicknotch_set_ignores_mouse_events(void *nsWindow, int ignore) {
    NSWindow *window = (__bridge NSWindow *)nsWindow;
    BOOL flag = ignore ? YES : NO;
    dispatch_async(dispatch_get_main_queue(), ^{
        window.ignoresMouseEvents = flag;
    });
}

void quicknotch_set_window_level(void *nsWindow, int level) {
    NSWindow *window = (__bridge NSWindow *)nsWindow;
    dispatch_async(dispatch_get_main_queue(), ^{
        window.level = (NSWindowLevel)level;
    });
}

void quicknotch_set_collection_behavior(void *nsWindow, unsigned long long behavior) {
    NSWindow *window = (__bridge NSWindow *)nsWindow;
    dispatch_async(dispatch_get_main_queue(), ^{
        window.collectionBehavior = (NSWindowCollectionBehavior)behavior;
    });
}

void quicknotch_set_frame_top_gap(void *nsWindow, double topGap) {
    NSWindow *window = (__bridge NSWindow *)nsWindow;
    dispatch_async(dispatch_get_main_queue(), ^{
        NSScreen *screen = window.screen ?: NSScreen.mainScreen;
        NSRect s = screen.frame;
        NSRect f = window.frame;
        double topCocoaY = s.origin.y + s.size.height - topGap;
        NSRect target = NSMakeRect(
            s.origin.x + (s.size.width - f.size.width) / 2.0,
            topCocoaY - f.size.height,
            f.size.width,
            f.size.height);
        if (NSEqualRects(f, target)) {
            return;
        }
        NSInteger restore = window.level;
        if (restore < NSStatusWindowLevel) {
            window.level = NSStatusWindowLevel;
        }
        dispatch_async(dispatch_get_main_queue(), ^{
            [window setFrame:target display:NO];
            window.level = restore;
        });
    });
}

int quicknotch_get_window_cg_origin(void *nsWindow, double *x, double *y) {
    if (nsWindow == NULL) {
        return 0;
    }
    NSWindow *window = (__bridge NSWindow *)nsWindow;
    __block NSRect frame = NSZeroRect;
    __block NSRect screenFrame = NSZeroRect;
    runOnMainSync(^{
        frame = window.frame;
        NSScreen *screen = window.screen ?: NSScreen.mainScreen;
        screenFrame = screen.frame;
    });
    if (frame.size.width <= 0.0 || frame.size.height <= 0.0) {
        return 0;
    }
    double cgTop = screenFrame.origin.y + screenFrame.size.height;
    double topLeftY = cgTop - (frame.origin.y + frame.size.height);
    *x = frame.origin.x;
    *y = topLeftY;
    return 1;
}

void quicknotch_set_activation_policy(int policy) {
    dispatch_async(dispatch_get_main_queue(), ^{
        [NSApp setActivationPolicy:(NSApplicationActivationPolicy)policy];
    });
}

int quicknotch_post_notification(const char *title, const char *body, int sound) {
    NSBundle *mainBundle = [NSBundle mainBundle];
    BOOL isAppBundle = mainBundle.bundleIdentifier.length > 0 &&
        [[[mainBundle bundlePath] pathExtension] isEqualToString:@"app"];
    if (!isAppBundle) return 0;
    NSString *t = [NSString stringWithUTF8String:(title ?: "")];
    NSString *b = [NSString stringWithUTF8String:(body ?: "")];
    dispatch_async(dispatch_get_main_queue(), ^{
        @try {
            UNUserNotificationCenter *center = [UNUserNotificationCenter currentNotificationCenter];
            [center requestAuthorizationWithOptions:(UNAuthorizationOptionAlert | UNAuthorizationOptionSound)
                                  completionHandler:^(BOOL granted, NSError *error) {}];
            UNMutableNotificationContent *content = [[UNMutableNotificationContent alloc] init];
            content.title = t;
            content.body = b;
            if (sound) content.sound = [UNNotificationSound defaultSound];
            NSString *identifier = [NSString stringWithFormat:@"agent-done-%lld",
                (long long)([[NSDate date] timeIntervalSince1970] * 1000)];
            [center addNotificationRequest:[UNNotificationRequest requestWithIdentifier:identifier
                                                                                 content:content
                                                                                 trigger:nil]
                             withCompletionHandler:nil];
        } @catch (NSException *exception) {
            NSLog(@"QuickNotch: notification post failed: %@", exception.reason);
        }
    });
    return 1;
}

void quicknotch_activate_app(void) {
    dispatch_async(dispatch_get_main_queue(), ^{
        [NSApp activateIgnoringOtherApps:YES];
    });
}

#import <dlfcn.h>
#import <objc/message.h>

typedef void *CGSConnectionID;
typedef CGSConnectionID (*CGSMainConnectionIDFn)(void);
typedef int (*CGSSetWindowBackgroundBlurRadiusFn)(CGSConnectionID, long, long long);

static CGSMainConnectionIDFn sCGSMainConnectionID = NULL;
static CGSSetWindowBackgroundBlurRadiusFn sCGSSetWindowBackgroundBlurRadius = NULL;
static BOOL sCGSResolved = NO;

static void resolveBlurSymbols(void) {
    if (sCGSResolved) return;
    sCGSResolved = YES;
    sCGSMainConnectionID = (CGSMainConnectionIDFn)dlsym(RTLD_DEFAULT, "CGSMainConnectionID");
    sCGSSetWindowBackgroundBlurRadius =
        (CGSSetWindowBackgroundBlurRadiusFn)dlsym(RTLD_DEFAULT, "CGSSetWindowBackgroundBlurRadius");
    if (sCGSSetWindowBackgroundBlurRadius == NULL) {
        void *skyLight = dlopen("/System/Library/PrivateFrameworks/SkyLight.framework/SkyLight", RTLD_NOW);
        if (skyLight == NULL) {
            skyLight = dlopen("/System/Library/Frameworks/ApplicationServices.framework/ApplicationServices",
                              RTLD_NOW);
        }
        if (skyLight != NULL) {
            if (sCGSMainConnectionID == NULL) {
                sCGSMainConnectionID = (CGSMainConnectionIDFn)dlsym(skyLight, "CGSMainConnectionID");
            }
            sCGSSetWindowBackgroundBlurRadius =
                (CGSSetWindowBackgroundBlurRadiusFn)dlsym(skyLight, "CGSSetWindowBackgroundBlurRadius");
        }
    }
}

static const CGFloat kQNBlurEdgePad = 4.0;

@interface QNPureBlurView : NSVisualEffectView
@property (nonatomic) double blurRadius;
@end

static BOOL qnLayerContainsBackdrop(CALayer *layer) {
    if ([NSStringFromClass([layer class]) isEqualToString:@"CABackdropLayer"]) {
        return YES;
    }
    for (CALayer *child in layer.sublayers) {
        if (qnLayerContainsBackdrop(child)) {
            return YES;
        }
    }
    return NO;
}

static void qnApplyBlurRadius(CALayer *backdrop, double radius) {
    @try {
        [backdrop setValue:@(radius) forKeyPath:@"filters.gaussianBlur.inputRadius"];
    } @catch (__unused NSException *exception) {
    }
}

static void qnStripTintLayers(CALayer *layer, double blurRadius) {
    for (CALayer *child in layer.sublayers) {
        if ([NSStringFromClass([child class]) isEqualToString:@"CABackdropLayer"]) {
            NSArray *filters = child.filters;
            if (filters.count > 0) {
                NSMutableArray *kept = [NSMutableArray arrayWithCapacity:filters.count];
                for (id filter in filters) {
                    if (![[filter description] containsString:@"colorSaturate"]) {
                        [kept addObject:filter];
                    }
                }
                if (kept.count > 0) {
                    child.filters = kept;
                }
            }
            qnApplyBlurRadius(child, blurRadius);
            child.hidden = NO;
        } else if (qnLayerContainsBackdrop(child)) {
            qnStripTintLayers(child, blurRadius);
        } else {
            child.hidden = YES;
        }
    }
}

@implementation QNPureBlurView

- (void)updateLayer {
    [super updateLayer];
    qnStripTintLayers(self.layer, self.blurRadius);
}

- (void)setBlurRadius:(double)blurRadius {
    _blurRadius = blurRadius;
    qnStripTintLayers(self.layer, blurRadius);
    [self setNeedsDisplay:YES];
}

@end

@interface QNGlassPanel : NSPanel
@end

@implementation QNGlassPanel

- (BOOL)isKeyWindow {
    return YES;
}

- (BOOL)canBecomeKey {
    return NO;
}

- (BOOL)canBecomeMain {
    return NO;
}

@end

static NSWindow *sBlurWindow = nil;
static QNPureBlurView *sBlurEffect = nil;
static NSWindow *sBlurParent = nil;
static NSTimer *sBlurSyncTimer = nil;
static id sBlurCloseObserver = nil;
static double sIslandW = 0;
static double sIslandH = 0;
static double sIslandTop = 0;
static double sIslandBlurRadius = 0;
static long sBlurAppliedWid = -1;
static long long sBlurAppliedRadius = -1;

static NSWindow *sGlassWindow = nil;
static NSView *sGlassView = nil;
static NSWindow *sGlassParent = nil;
static NSTimer *sGlassSyncTimer = nil;
static id sGlassCloseObserver = nil;
static double sGlassW = 0;
static double sGlassH = 0;
static double sGlassTop = 0;

static const NSInteger kQNGlassVariant = 11;

static BOOL qnSetterMatches(NSView *view, NSString *name, char expectedArg) {
    Method method = class_getInstanceMethod([view class], NSSelectorFromString(name));
    if (method == NULL || method_getNumberOfArguments(method) != 3) return NO;
    char *returnType = method_copyReturnType(method);
    BOOL returnsVoid = returnType != NULL && returnType[0] == 'v';
    free(returnType);
    char *argumentType = method_copyArgumentType(method, 2);
    BOOL argumentMatches = argumentType != NULL &&
        (expectedArg == 'p' ? strstr(argumentType, "CGPath") != NULL
                           : argumentType[0] == expectedArg);
    free(argumentType);
    return returnsVoid && argumentMatches;
}

static void setGlassVariant(NSView *glass) {
    if (glass == nil || !qnSetterMatches(glass, @"set_variant:", 'q')) return;
    SEL selector = NSSelectorFromString(@"set_variant:");
    ((void (*)(id, SEL, NSInteger))objc_msgSend)(glass, selector, kQNGlassVariant);
}

static BOOL qnLiquidGlassAvailable(void) {
    return NSClassFromString(@"NSGlassEffectView") != Nil;
}

int quicknotch_liquid_glass_available(void) {
    return qnLiquidGlassAvailable() ? 1 : 0;
}

static NSView *qnCreateGlassEffectView(NSRect bounds) {
    Class glassClass = NSClassFromString(@"NSGlassEffectView");
    if (glassClass == Nil) return nil;
    NSView *glass = [[glassClass alloc] initWithFrame:bounds];
    [glass setValue:@(1) forKey:@"style"];
    setGlassVariant(glass);
    NSView *content = [[NSView alloc] initWithFrame:bounds];
    content.wantsLayer = YES;
    content.autoresizingMask = NSViewWidthSizable | NSViewHeightSizable;
    [glass setValue:content forKey:@"contentView"];
    glass.wantsLayer = YES;
    glass.layer.masksToBounds = YES;
    glass.autoresizingMask = NSViewWidthSizable | NSViewHeightSizable;
    return glass;
}

static double qnBlurRadius(double intensity) {
    double normalized = MIN(MAX(intensity, 0.0), 40.0) / 40.0;
    return 12.0 * normalized * sqrt(normalized);
}

static void applyHelperBlurRadius(long long radius);

static CGPathRef createIslandPath(CGRect b, double cornerRadius, int roundTop) {
    double w = b.size.width, h = b.size.height;
    CGMutablePathRef p = CGPathCreateMutable();
    if (roundTop) {
        CGPathMoveToPoint(p, NULL, cornerRadius, 0);
        CGPathAddLineToPoint(p, NULL, w - cornerRadius, 0);
        if (cornerRadius > 0) {
            CGPathAddArcToPoint(p, NULL, w, 0, w, cornerRadius, cornerRadius);
        }
        CGPathAddLineToPoint(p, NULL, w, h - cornerRadius);
        if (cornerRadius > 0) {
            CGPathAddArcToPoint(p, NULL, w, h, w - cornerRadius, h, cornerRadius);
        }
        CGPathAddLineToPoint(p, NULL, cornerRadius, h);
        if (cornerRadius > 0) {
            CGPathAddArcToPoint(p, NULL, 0, h, 0, h - cornerRadius, cornerRadius);
        }
        CGPathAddLineToPoint(p, NULL, 0, cornerRadius);
        if (cornerRadius > 0) {
            CGPathAddArcToPoint(p, NULL, 0, 0, cornerRadius, 0, cornerRadius);
        }
    } else {
        double shoulder = MIN(w * 0.026, h * 0.28);
        double bottomR = cornerRadius;
        CGPathMoveToPoint(p, NULL, 0, 0);
        CGPathAddLineToPoint(p, NULL, w, 0);
        CGPathAddQuadCurveToPoint(p, NULL, w - shoulder, 0.5 * shoulder,
                                  w - shoulder, shoulder);
        CGPathAddLineToPoint(p, NULL, w - shoulder, h - bottomR);
        CGPathAddQuadCurveToPoint(p, NULL, w - shoulder, h,
                                  w - shoulder - bottomR, h);
        CGPathAddLineToPoint(p, NULL, shoulder + bottomR, h);
        CGPathAddQuadCurveToPoint(p, NULL, shoulder, h,
                                  shoulder, h - bottomR);
        CGPathAddLineToPoint(p, NULL, shoulder, shoulder);
        CGPathAddQuadCurveToPoint(p, NULL, shoulder, 0.5 * shoulder, 0, 0);
    }
    CGPathCloseSubpath(p);
    return p;
}

static NSRect blurWindowRect(NSRect island) {
    return NSInsetRect(island, -kQNBlurEdgePad, -kQNBlurEdgePad);
}

static void applyHelperShapeMask(double cornerRadius, int roundTop) {
    if (sBlurWindow == nil) return;
    CGRect b = NSInsetRect(sBlurWindow.contentView.bounds, kQNBlurEdgePad, kQNBlurEdgePad);
    if (b.size.width <= 0 || b.size.height <= 0) return;
    NSView *views[2] = { sBlurWindow.contentView, sBlurEffect };
    [CATransaction begin];
    [CATransaction setDisableActions:YES];
    [CATransaction setAnimationDuration:0];
    for (int i = 0; i < 2; i++) {
        NSView *v = views[i];
        if (v == nil) continue;
        v.wantsLayer = YES;
        CALayer *layer = v.layer;
        if (layer == nil) continue;
        BOOL flipped = v.isFlipped;
        CGPathRef local = createIslandPath(CGRectMake(0, 0, b.size.width, b.size.height),
                                           cornerRadius, roundTop);
        CGAffineTransform transform = flipped
            ? CGAffineTransformMake(1, 0, 0, 1, b.origin.x, b.origin.y)
            : CGAffineTransformMake(1, 0, 0, -1, b.origin.x, b.origin.y + b.size.height);
        CGPathRef path = CGPathCreateCopyByTransformingPath(local, &transform);
        CGPathRelease(local);
        CAShapeLayer *mask = (CAShapeLayer *)layer.mask;
        if (![mask isKindOfClass:[CAShapeLayer class]]) {
            mask = [CAShapeLayer layer];
            layer.mask = mask;
        }
        mask.path = path;
        CGPathRelease(path);
    }
    [CATransaction commit];
}

static void applyGlassPath(NSView *glass, double cornerRadius, int roundTop) {
    if (glass == nil) return;
    NSRect b = glass.bounds;
    if (b.size.width <= 0 || b.size.height <= 0) return;
    CGPathRef local = createIslandPath(CGRectMake(0, 0, b.size.width, b.size.height),
                                       cornerRadius, roundTop);
    CGAffineTransform transform = CGAffineTransformMake(1, 0, 0, -1, 0, b.size.height);
    CGPathRef path = CGPathCreateCopyByTransformingPath(local, &transform);
    CGPathRelease(local);
    if (qnSetterMatches(glass, @"_setPath:", 'p')) {
        SEL selector = NSSelectorFromString(@"_setPath:");
        ((void (*)(id, SEL, CGPathRef))objc_msgSend)(glass, selector, path);
    } else {
        [CATransaction begin];
        [CATransaction setDisableActions:YES];
        [CATransaction setAnimationDuration:0];
        CAShapeLayer *mask = (CAShapeLayer *)glass.layer.mask;
        if (![mask isKindOfClass:[CAShapeLayer class]]) {
            mask = [CAShapeLayer layer];
            glass.layer.mask = mask;
        }
        mask.path = path;
        [CATransaction commit];
    }
    CGPathRelease(path);
}

static void applyGlassGeometry(NSRect island) {
    if (sGlassWindow == nil) return;
    [CATransaction begin];
    [CATransaction setDisableActions:YES];
    [CATransaction setAnimationDuration:0];
    if (!NSEqualRects(sGlassWindow.frame, island)) {
        [sGlassWindow setFrame:island display:NO];
    }
    sGlassView.frame = sGlassWindow.contentView.bounds;
    [CATransaction commit];
}

static void syncGlassWindow(void) {
    if (sGlassWindow == nil || sGlassParent == nil) return;
    if (![sGlassParent isVisible]) {
        if (sGlassWindow.isVisible) [sGlassWindow orderOut:nil];
        return;
    }
    NSRect parent = sGlassParent.frame;
    NSRect island = NSMakeRect(NSMidX(parent) - sGlassW / 2.0,
                               NSMaxY(parent) - sGlassTop - sGlassH, sGlassW, sGlassH);
    applyGlassGeometry(island);
    if (sGlassWindow.level != sGlassParent.level) {
        sGlassWindow.level = sGlassParent.level;
    }
    [sGlassWindow orderWindow:NSWindowBelow relativeTo:[sGlassParent windowNumber]];
}

static void closeGlass(void) {
    if (sGlassCloseObserver != nil) {
        [[NSNotificationCenter defaultCenter] removeObserver:sGlassCloseObserver];
        sGlassCloseObserver = nil;
    }
    if (sGlassSyncTimer != nil) {
        [sGlassSyncTimer invalidate];
        sGlassSyncTimer = nil;
    }
    if (sGlassWindow != nil) {
        [sGlassWindow close];
        sGlassWindow = nil;
        sGlassView = nil;
    }
    sGlassParent = nil;
    sGlassW = 0;
    sGlassH = 0;
    sGlassTop = 0;
}

static void applyGlass(NSWindow *window, double w, double h,
                       double cornerRadius, int roundTop, double top) {
    if (window == nil || w <= 0 || h <= 0) return;
    if (sGlassWindow != nil && sGlassParent != window) {
        closeGlass();
    }
    sGlassW = w;
    sGlassH = h;
    sGlassTop = MAX(0.0, top);
    NSRect parent = window.frame;
    NSRect island = NSMakeRect(NSMidX(parent) - w / 2.0,
                               NSMaxY(parent) - sGlassTop - h, w, h);
    if (sGlassWindow == nil) {
        sGlassWindow = [[QNGlassPanel alloc]
            initWithContentRect:island
                      styleMask:(NSWindowStyleMaskBorderless | NSWindowStyleMaskNonactivatingPanel)
                        backing:NSBackingStoreBuffered
                          defer:NO];
        sGlassWindow.backgroundColor = NSColor.clearColor;
        sGlassWindow.opaque = NO;
        sGlassWindow.hasShadow = NO;
        [(NSPanel *)sGlassWindow setHidesOnDeactivate:NO];
        sGlassWindow.collectionBehavior =
            NSWindowCollectionBehaviorCanJoinAllSpaces |
            NSWindowCollectionBehaviorStationary |
            NSWindowCollectionBehaviorFullScreenAuxiliary |
            NSWindowCollectionBehaviorIgnoresCycle;
        sGlassWindow.level = window.level;
        sGlassWindow.ignoresMouseEvents = YES;
        sGlassParent = window;
        NSView *root = [[NSView alloc] initWithFrame:NSMakeRect(0, 0, w, h)];
        root.wantsLayer = YES;
        root.autoresizingMask = NSViewWidthSizable | NSViewHeightSizable;
        sGlassWindow.contentView = root;
        sGlassView = qnCreateGlassEffectView(root.bounds);
        if (sGlassView == nil) {
            closeGlass();
            return;
        }
        [root addSubview:sGlassView];
        sGlassCloseObserver = [[NSNotificationCenter defaultCenter]
            addObserverForName:NSWindowWillCloseNotification
                        object:window
                         queue:nil
                    usingBlock:^(__unused NSNotification *note) {
                        closeGlass();
                    }];
        sGlassSyncTimer = [NSTimer timerWithTimeInterval:0.25 repeats:YES
            block:^(NSTimer *t) { syncGlassWindow(); }];
        [[NSRunLoop mainRunLoop] addTimer:sGlassSyncTimer
                                  forMode:NSRunLoopCommonModes];
        [sGlassWindow orderWindow:NSWindowBelow relativeTo:[window windowNumber]];
    }
    applyGlassGeometry(island);
    if (sGlassWindow.level != window.level) {
        sGlassWindow.level = window.level;
    }
    [sGlassWindow orderWindow:NSWindowBelow relativeTo:[window windowNumber]];
    [sGlassView setValue:@(cornerRadius) forKey:@"cornerRadius"];
    applyGlassPath(sGlassView, cornerRadius, roundTop);
}

static void applyHelperGeometry(NSRect island) {
    [CATransaction begin];
    [CATransaction setDisableActions:YES];
    [CATransaction setAnimationDuration:0];
    NSRect frame = blurWindowRect(island);
    if (!NSEqualRects(sBlurWindow.frame, frame)) {
        [sBlurWindow setFrame:frame display:NO];
    }
    sBlurEffect.alphaValue = 1.0;
    [CATransaction commit];
}

static void syncBlurWindow(void) {
    if (sBlurWindow == nil || sBlurParent == nil) return;
    if (![sBlurParent isVisible]) {
        if (sBlurWindow.isVisible) [sBlurWindow orderOut:nil];
        return;
    }
    if (!sBlurWindow.isVisible) {
        [sBlurWindow orderWindow:NSWindowBelow relativeTo:[sBlurParent windowNumber]];
        sBlurAppliedWid = -1;
        sBlurAppliedRadius = -1;
        long long radius = (long long)llround(sIslandBlurRadius);
        applyHelperBlurRadius(radius);
        long long pending = radius;
        dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 250 * NSEC_PER_MSEC),
                       dispatch_get_main_queue(), ^{
            applyHelperBlurRadius(pending);
        });
        return;
    }
    NSRect parent = sBlurParent.frame;
    NSRect island = NSMakeRect(NSMidX(parent) - sIslandW / 2.0,
                               NSMaxY(parent) - sIslandTop - sIslandH, sIslandW, sIslandH);
    applyHelperGeometry(island);
    if (sBlurWindow.level != sBlurParent.level) {
        sBlurWindow.level = sBlurParent.level;
    }
    [sBlurWindow orderWindow:NSWindowBelow relativeTo:[sBlurParent windowNumber]];
}

static void applyHelperBlurRadius(long long radius) {
    if (sCGSMainConnectionID == NULL || sCGSSetWindowBackgroundBlurRadius == NULL) return;
    long windowId = (sBlurWindow != nil) ? (long)[sBlurWindow windowNumber] : 0;
    if (windowId == 0) return;
    if (windowId == sBlurAppliedWid && radius == sBlurAppliedRadius) return;
    sCGSSetWindowBackgroundBlurRadius(sCGSMainConnectionID(), windowId, radius);
    sBlurAppliedWid = windowId;
    sBlurAppliedRadius = radius;
}

static void closeBlurWindow(void) {
    if (sBlurCloseObserver != nil) {
        [[NSNotificationCenter defaultCenter] removeObserver:sBlurCloseObserver];
        sBlurCloseObserver = nil;
    }
    if (sBlurSyncTimer != nil) {
        [sBlurSyncTimer invalidate];
        sBlurSyncTimer = nil;
    }
    if (sBlurWindow != nil) {
        [sBlurWindow close];
        sBlurWindow = nil;
        sBlurEffect = nil;
    }
    sBlurParent = nil;
    sIslandW = 0;
    sIslandH = 0;
    sIslandTop = 0;
    sBlurAppliedWid = -1;
    sBlurAppliedRadius = -1;
}

void quicknotch_set_content_blur(void *nsWindow, int enabled,
                                 double w, double h,
                                 double cornerRadius, int roundTop,
                                 double intensity, double top, int liquidGlass) {
    NSWindow *window = (__bridge NSWindow *)nsWindow;
    void (^applyBlock)(void) = ^{
        resolveBlurSymbols();
        if (!enabled) {
            closeBlurWindow();
            closeGlass();
            return;
        }
        double clamped = MAX(0.0, intensity);
        double radius = qnBlurRadius(clamped);
        BOOL wantGlass = liquidGlass && qnLiquidGlassAvailable();
        if (w <= 0 || h <= 0) return;
        if (wantGlass) {
            closeBlurWindow();
            applyGlass(window, w, h, cornerRadius, roundTop, MAX(0.0, top));
            return;
        }
        closeGlass();
        if (sBlurWindow == nil || sBlurParent != window) {
            closeBlurWindow();
        }
        sIslandW = w;
        sIslandH = h;
        sIslandTop = MAX(0.0, top);
        sIslandBlurRadius = radius;
        if (sBlurWindow == nil) {
            sBlurParent = window;
            NSRect parent = window.frame;
            NSRect island = NSMakeRect(NSMidX(parent) - w / 2.0,
                                       NSMaxY(parent) - top - h, w, h);
            sBlurWindow = [[NSPanel alloc]
                initWithContentRect:blurWindowRect(island)
                          styleMask:(NSWindowStyleMaskBorderless | NSWindowStyleMaskNonactivatingPanel)
                            backing:NSBackingStoreBuffered
                              defer:NO];
            sBlurWindow.backgroundColor = NSColor.clearColor;
            sBlurWindow.opaque = NO;
            sBlurWindow.hasShadow = NO;
            [(NSPanel *)sBlurWindow setHidesOnDeactivate:NO];
            sBlurWindow.collectionBehavior =
                NSWindowCollectionBehaviorCanJoinAllSpaces |
                NSWindowCollectionBehaviorStationary |
                NSWindowCollectionBehaviorFullScreenAuxiliary |
                NSWindowCollectionBehaviorIgnoresCycle;
            sBlurWindow.level = window.level;
            sBlurWindow.ignoresMouseEvents = YES;
            sBlurCloseObserver = [[NSNotificationCenter defaultCenter]
                addObserverForName:NSWindowWillCloseNotification
                            object:window
                             queue:nil
                        usingBlock:^(__unused NSNotification *note) {
                            closeBlurWindow();
                        }];
            QNPureBlurView *blurView = [[QNPureBlurView alloc]
                initWithFrame:sBlurWindow.contentView.bounds];
            blurView.material = NSVisualEffectMaterialPopover;
            blurView.appearance =
                [NSAppearance appearanceNamed:NSAppearanceNameVibrantDark];
            blurView.blendingMode = NSVisualEffectBlendingModeBehindWindow;
            blurView.state = NSVisualEffectStateActive;
            blurView.wantsLayer = YES;
            blurView.autoresizingMask = NSViewWidthSizable | NSViewHeightSizable;
            sBlurEffect = blurView;
            if (sBlurEffect == nil) {
                closeBlurWindow();
                return;
            }
            [sBlurWindow.contentView addSubview:sBlurEffect];
            [sBlurWindow orderWindow:NSWindowBelow relativeTo:[window windowNumber]];
            applyHelperGeometry(island);
            if (sBlurSyncTimer == nil) {
                sBlurSyncTimer = [NSTimer timerWithTimeInterval:0.25 repeats:YES
                    block:^(NSTimer *t) { syncBlurWindow(); }];
                [[NSRunLoop mainRunLoop] addTimer:sBlurSyncTimer
                                          forMode:NSRunLoopCommonModes];
            }
        } else {
            NSRect parent = window.frame;
            NSRect island = NSMakeRect(NSMidX(parent) - w / 2.0,
                                       NSMaxY(parent) - top - h, w, h);
            applyHelperGeometry(island);
        }
        sBlurEffect.blurRadius = radius;
        applyHelperShapeMask(cornerRadius, roundTop);
        if (!sBlurWindow.visible) {
            [sBlurWindow orderWindow:NSWindowBelow relativeTo:[window windowNumber]];
        }
        long long pendingRadius = (long long)llround(radius);
        dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 250 * NSEC_PER_MSEC),
                       dispatch_get_main_queue(), ^{
            applyHelperBlurRadius(pendingRadius);
        });
        applyHelperBlurRadius((long long)llround(radius));
    };
    if ([NSThread isMainThread]) {
        applyBlock();
    } else {
        dispatch_async(dispatch_get_main_queue(), applyBlock);
    }
}


int quicknotch_capture_backdrop(void *nsWindow, double rectX, double rectY,
                                double rectW, double rectH, double scale,
                                int padPx, int outW, int outH, unsigned char *out) {
    if (nsWindow == NULL || out == NULL || outW <= 0 || outH <= 0) return 0;
    if (rectW <= 0.0 || rectH <= 0.0 || scale <= 0.01) return 0;
    NSWindow *window = (__bridge NSWindow *)nsWindow;
    __block NSRect frame = NSZeroRect;
    __block NSRect screenFrame = NSZeroRect;
    __block long windowNumber = 0;
    runOnMainSync(^{
        frame = window.frame;
        NSScreen *screen = window.screen ?: NSScreen.mainScreen;
        screenFrame = screen.frame;
        windowNumber = (long)[window windowNumber];
    });
    if (windowNumber <= 0 || frame.size.width <= 0.0 || frame.size.height <= 0.0) return 0;
    double cgTop = screenFrame.origin.y + screenFrame.size.height;
    double windowX = frame.origin.x;
    double windowY = cgTop - (frame.origin.y + frame.size.height);
    double padPoints = padPx / scale;
    CGRect captureRect = CGRectMake(
        windowX + rectX / scale - padPoints,
        windowY + rectY / scale - padPoints,
        rectW / scale + padPoints * 2.0,
        rectH / scale + padPoints * 2.0
    );
    CGImageRef image = CGWindowListCreateImage(
        captureRect,
        kCGWindowListOptionOnScreenBelowWindow,
        (CGWindowID)windowNumber,
        kCGWindowImageBoundsIgnoreFraming
    );
    if (image == NULL) return 0;
    CGColorSpaceRef colorSpace = CGColorSpaceCreateDeviceRGB();
    CGContextRef context = CGBitmapContextCreate(
        out,
        (size_t)outW,
        (size_t)outH,
        8,
        (size_t)outW * 4,
        colorSpace,
        kCGImageAlphaPremultipliedFirst | kCGBitmapByteOrder32Little
    );
    CGColorSpaceRelease(colorSpace);
    if (context == NULL) {
        CGImageRelease(image);
        return 0;
    }
    CGContextSetInterpolationQuality(context, kCGInterpolationLow);
    CGContextDrawImage(context, CGRectMake(0, 0, outW, outH), image);
    CGContextRelease(context);
    CGImageRelease(image);
    return 1;
}
