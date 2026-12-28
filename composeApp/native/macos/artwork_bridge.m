
#import <Foundation/Foundation.h>
#import <dispatch/dispatch.h>

typedef void (^MRInfoCompletion)(CFDictionaryRef);
typedef void (*MRGetInfoFn)(dispatch_queue_t, MRInfoCompletion);
typedef void (*MRGetPidFn)(dispatch_queue_t, void (^)(int));

static void WarmConnection(MRGetPidFn getPid) {
    if (!getPid) return;
    dispatch_semaphore_t sem = dispatch_semaphore_create(0);
    getPid(dispatch_get_global_queue(QOS_CLASS_USER_INITIATED, 0), ^(int pid) {
        (void)pid;
        dispatch_semaphore_signal(sem);
    });
    dispatch_semaphore_wait(sem, dispatch_time(DISPATCH_TIME_NOW, 2 * NSEC_PER_SEC));
}

static NSString *StringOrEmpty(id value) {
    return [value isKindOfClass:[NSString class]] ? value : @"";
}

static NSDictionary *QueryInfo(MRGetInfoFn getInfo) {
    __block NSDictionary *info = nil;
    dispatch_semaphore_t sem = dispatch_semaphore_create(0);
    getInfo(dispatch_get_global_queue(QOS_CLASS_USER_INITIATED, 0),
        ^(CFDictionaryRef d) {
            if (d) info = [(__bridge NSDictionary *)d copy];
            dispatch_semaphore_signal(sem);
        });
    if (dispatch_semaphore_wait(sem,
            dispatch_time(DISPATCH_TIME_NOW, 2 * NSEC_PER_SEC)) != 0) {
        return nil;
    }
    return info;
}

void qn_artwork_get(void) {
    @autoreleasepool {
        NSString *trackId = nil;
        NSData *art = nil;
        CFBundleRef bundle = CFBundleCreate(kCFAllocatorDefault,
            (__bridge CFURLRef)[NSURL fileURLWithPath:
                @"/System/Library/PrivateFrameworks/MediaRemote.framework"]);
        if (bundle) {
            MRGetInfoFn getInfo = (MRGetInfoFn)CFBundleGetFunctionPointerForName(
                bundle, CFSTR("MRMediaRemoteGetNowPlayingInfo"));
            MRGetPidFn getPid = (MRGetPidFn)CFBundleGetFunctionPointerForName(
                bundle, CFSTR("MRMediaRemoteGetNowPlayingApplicationPID"));
            if (getInfo) {
                WarmConnection(getPid);
                NSTimeInterval deadline =
                    [NSDate timeIntervalSinceReferenceDate] + 7.0;
                NSString *baseline = nil;
                for (;;) {
                    trackId = nil;
                    art = nil;
                    NSDictionary *info = QueryInfo(getInfo);
                    if (info) {
                        NSString *title = StringOrEmpty(
                            info[@"kMRMediaRemoteNowPlayingInfoTitle"]);
                        if (title.length) {
                            trackId = [@[
                                title,
                                StringOrEmpty(info[@"kMRMediaRemoteNowPlayingInfoArtist"]),
                                StringOrEmpty(info[@"kMRMediaRemoteNowPlayingInfoAlbum"])
                            ] componentsJoinedByString:@"|"];
                            id artData = info[@"kMRMediaRemoteNowPlayingInfoArtworkData"];
                            if ([artData isKindOfClass:[NSData class]] &&
                                [(NSData *)artData length] > 16) {
                                art = artData;
                            }
                        }
                    }
                    if (!baseline && trackId) baseline = trackId;
                    BOOL moved = baseline && trackId &&
                        ![trackId isEqualToString:baseline];
                    if (art || moved) break;
                    if ([NSDate timeIntervalSinceReferenceDate] >= deadline) break;
                    [NSThread sleepForTimeInterval:0.3];
                }
            }
            CFRelease(bundle);
        }
        NSMutableDictionary *payload = [NSMutableDictionary dictionary];
        payload[@"id"] = trackId ? trackId : [NSNull null];
        if (art) {
            NSString *b64 = [art base64EncodedStringWithOptions:0];
            payload[@"art"] = b64.length ? b64 : [NSNull null];
        } else {
            payload[@"art"] = [NSNull null];
        }
        NSData *json = [NSJSONSerialization dataWithJSONObject:payload
                                                       options:0
                                                         error:nil];
        NSString *line = json ?
            [[NSString alloc] initWithData:json encoding:NSUTF8StringEncoding] :
            @"{\"id\":null,\"art\":null}";
        printf("%s\n", line.UTF8String);
        fflush(stdout);
    }
}
