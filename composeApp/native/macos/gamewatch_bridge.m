#import <Foundation/Foundation.h>
#import <AppKit/AppKit.h>
#import <CoreGraphics/CoreGraphics.h>
#import <unistd.h>
#include <stdio.h>
#include <string.h>


static BOOL QNIsShellOwner(NSString *name) {
    if (name.length == 0) return YES;
    static NSSet<NSString *> *shells = nil;
    static dispatch_once_t once;
    dispatch_once(&once, ^{
        shells = [NSSet setWithArray:@[
            @"Window Server", @"Dock", @"Finder", @"SystemUIServer",
            @"Control Center", @"Notification Center", @"Spotlight",
            @"QuickNotch", @"loginwindow", @"UserNotificationCenter",
            @"TextInputMenuAgent", @"Universal Control"
        ]];
    });
    return [shells containsObject:name];
}

int qn_fullscreen_game(char *out, int outLen) {
    if (out != NULL && outLen > 0) out[0] = '\0';

    const CGRect screen = CGDisplayBounds(CGMainDisplayID());
    if (screen.size.width < 1.0 || screen.size.height < 1.0) return 0;

    CGWindowListOption options =
        kCGWindowListOptionOnScreenOnly | kCGWindowListExcludeDesktopElements;
    CFArrayRef windows = CGWindowListCopyWindowInfo(options, kCGNullWindowID);
    if (windows == NULL) return 0;

    const pid_t self = getpid();
    const CGFloat tolerance = 2.0;
    int found = 0;

    for (CFIndex i = 0; i < CFArrayGetCount(windows) && !found; i++) {
        CFDictionaryRef window = CFArrayGetValueAtIndex(windows, i);
        if (window == NULL) continue;

        CFNumberRef layerRef = CFDictionaryGetValue(window, kCGWindowLayer);
        int layer = 0;
        if (layerRef == NULL || !CFNumberGetValue(layerRef, kCFNumberIntType, &layer)) continue;
        if (layer != 0) continue;

        CFDictionaryRef boundsRef = CFDictionaryGetValue(window, kCGWindowBounds);
        CGRect bounds = CGRectZero;
        if (boundsRef == NULL ||
            !CGRectMakeWithDictionaryRepresentation(boundsRef, &bounds)) continue;
        if (bounds.size.width < screen.size.width - tolerance ||
            bounds.size.height < screen.size.height - tolerance) continue;

        CFNumberRef pidRef = CFDictionaryGetValue(window, kCGWindowOwnerPID);
        pid_t pid = 0;
        if (pidRef == NULL || !CFNumberGetValue(pidRef, kCFNumberIntType, &pid)) continue;
        if (pid == self) continue;

        CFStringRef ownerRef = CFDictionaryGetValue(window, kCGWindowOwnerName);
        NSString *owner = (ownerRef != NULL)
            ? CFBridgingRelease(CFStringCreateCopy(kCFAllocatorDefault, ownerRef))
            : @"";
        if (QNIsShellOwner(owner)) continue;

        if (out != NULL && outLen > 0) {
            snprintf(out, (size_t)outLen, "%s", owner.UTF8String ?: "");
        }
        found = 1;
    }

    CFRelease(windows);
    return found;
}
