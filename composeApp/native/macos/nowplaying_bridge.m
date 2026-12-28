
#import <Foundation/Foundation.h>
#include <unistd.h>
#include <dlfcn.h>

static void ArmOrphanWatchdog(void) {
    NSTimer *timer = [NSTimer timerWithTimeInterval:1.0 repeats:YES block:^(NSTimer *__unused t) {
        if (getppid() == 1) exit(0);
    }];
    [[NSRunLoop mainRunLoop] addTimer:timer forMode:NSRunLoopCommonModes];
}

static NSString *const kJxaScript = @
    "ObjC.import('Foundation');\n"
    "ObjC.import('AppKit');\n"
    "function run(argv) {\n"
    "  var b = $.NSBundle.bundleWithPath('/System/Library/PrivateFrameworks/MediaRemote.framework'); b.load;\n"
    "  var req = $.NSClassFromString('MRNowPlayingRequest');\n"
    "  var item = req.localNowPlayingItem;\n"
    "  var path = req.localNowPlayingPlayerPath;\n"
    "  var client = path ? path.client : null;\n"
    "  if (argv[0] === 'cmd') {\n"
    "    var ctl = $.NSClassFromString('MRNowPlayingController').localRouteController;\n"
    "    ctl.sendCommandOptionsCompletion(Number(argv[1]), $.NSDictionary.alloc.init, null);\n"
    "    return JSON.stringify({ ok: true });\n"
    "  }\n"
    "  var info = item ? item.nowPlayingInfo : null;\n"
    "  if (!info || !info.valueForKey('kMRMediaRemoteNowPlayingInfoTitle')) {\n"
    "    return JSON.stringify({ state: 'none' });\n"
    "  }\n"
    "  var g = function(k, n) {\n"
    "    try { var v = info.valueForKey(k); return v ? Number(v.js) : null; } catch (e) { return null; }\n"
    "  };\n"
    "  var rate = g('kMRMediaRemoteNowPlayingInfoPlaybackRate', 1);\n"
    "  var pos = null;\n"
    "  try { pos = Number(item.metadata.calculatedPlaybackPosition); } catch (e) {}\n"
    "  if (pos === null || isNaN(pos)) pos = g('kMRMediaRemoteNowPlayingInfoElapsedTime', 1);\n"
    "  if (pos === null || isNaN(pos)) pos = 0;\n"
    "  var dur = g('kMRMediaRemoteNowPlayingInfoDuration', 1); if (dur === null) dur = 0;\n"
    "  var title = '' + info.valueForKey('kMRMediaRemoteNowPlayingInfoTitle').js;\n"
    "  var artistV = info.valueForKey('kMRMediaRemoteNowPlayingInfoArtist');\n"
    "  var albumV = info.valueForKey('kMRMediaRemoteNowPlayingInfoAlbum');\n"
    "  var name = client ? ('' + client.displayName.js) : '';\n"
    "  var nameId = null;\n"
    "  try { var bId = client.bundleIdentifier; nameId = bId ? ('' + bId.js) : null; } catch (e) {}\n"
    "  var art = null;\n"
    "  try {\n"
    "    var artData = info.valueForKey('kMRMediaRemoteNowPlayingInfoArtworkData');\n"
    "    if (artData && artData.length && artData.length > 16)\n"
    "      art = artData.base64EncodedStringWithOptions(0).js;\n"
    "  } catch (e) {}\n"
    "  var live = false;\n"
    "  try {\n"
    "    var md = item.metadata;\n"
    "    if (md) {\n"
    "      var lv = md.valueForKey('isAlwaysLive');\n"
    "      if (lv) live = Number(lv.js) > 0;\n"
    "    }\n"
    "  } catch (e) {}\n"
    "  var cat = '';\n"
    "  try {\n"
    "    if (client) {\n"
    "      var pid = Number(client.processIdentifier);\n"
    "      if (!isNaN(pid) && pid > 0) {\n"
    "        var runApp = $.NSRunningApplication.runningApplicationWithProcessIdentifier(pid);\n"
    "        var appUrl = runApp ? runApp.bundleURL : null;\n"
    "        if (appUrl) {\n"
    "          var appBundle = $.NSBundle.bundleWithURL(appUrl);\n"
    "          var catValue = appBundle ? appBundle.objectForInfoDictionaryKey('LSApplicationCategoryType') : null;\n"
    "          if (catValue) cat = '' + catValue.js;\n"
    "        }\n"
    "      }\n"
    "    }\n"
    "  } catch (e) {}\n"
    "  return JSON.stringify({\n"
    "    state: (rate > 0 ? 'playing' : 'paused'),\n"
    "    src: name,\n"
    "    srcId: nameId,\n"
    "    title: title,\n"
    "    artist: artistV ? ('' + artistV.js) : '',\n"
    "    album: albumV ? ('' + albumV.js) : '',\n"
    "    pos: Math.round(pos * 1000),\n"
    "    dur: Math.round(dur * 1000),\n"
    "    art: art,\n"
    "    cat: cat,\n"
    "    live: live,\n"
    "    id: title + '|' + (artistV ? artistV.js : '') + '|' + (albumV ? albumV.js : '')\n"
    "  });\n"
    "}\n";

enum {
    MRCommandTogglePlayPause = 2,
    MRCommandNextTrack = 4,
    MRCommandPreviousTrack = 5
};

static NSString *JxaPath(void) {
    NSString *dir = [NSTemporaryDirectory()
        stringByAppendingPathComponent:@"quicknotch-bridge"];
    [[NSFileManager defaultManager] createDirectoryAtPath:dir
                              withIntermediateDirectories:YES
                                               attributes:nil
                                                    error:nil];
    NSString *path = [dir stringByAppendingPathComponent:@"nowplaying.jxa"];
    NSString *existing = [NSString stringWithContentsOfFile:path encoding:NSUTF8StringEncoding error:nil];
    if (existing == nil || ![existing isEqualToString:kJxaScript]) {
        [kJxaScript writeToFile:path atomically:YES encoding:NSUTF8StringEncoding error:nil];
    }
    return path;
}

static dispatch_queue_t getEmitQueue(void) {
    static dispatch_queue_t q;
    static dispatch_once_t once;
    dispatch_once(&once, ^{
        q = dispatch_queue_create("quicknotch.emit", NULL);
    });
    return q;
}

static NSString *lastEmittedKey;

static NSString *const kJxaArtScript =
    @"tell application \"Music\" to set artData to data of artwork 1 of current track\n"
    @"set f to open for access (POSIX file \"/tmp/quicknotch-art.bin\") with write permission\n"
    @"write artData to f\n"
    @"close access f\n";

static void ArtFetched(void);
static void Poll(void);
static volatile BOOL artFetchInFlight;
static NSString *artContentId;
static NSString *artCacheB64;
static NSString *emittedArtId;

static NSString *ContentIdFromLine(NSString *line) {
    NSRange r = [line rangeOfString:@"\"id\":\""];
    if (r.location == NSNotFound) return @"";
    NSUInteger start = r.location + r.length;
    NSUInteger i = start;
    while (i < line.length) {
        unichar c = [line characterAtIndex:i];
        if (c == '"' && !(i > start && [line characterAtIndex:i - 1] == '\\')) break;
        i++;
    }
    if (i >= line.length || i <= start) return @"";
    return [line substringWithRange:NSMakeRange(start, i - start)];
}

static NSString *RunMusicArtScript(void) {
    NSTask *task = [[NSTask alloc] init];
    task.executableURL = [NSURL fileURLWithPath:@"/usr/bin/osascript"];
    task.arguments = @[ @"-e", kJxaArtScript ];
    NSPipe *devNull = [NSPipe pipe];
    task.standardOutput = devNull;
    task.standardError = devNull;
    NSError *err = nil;
    if (![task launchAndReturnError:&err]) return nil;
    dispatch_queue_t q = dispatch_queue_create("quicknotch.artd", NULL);
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 4 * NSEC_PER_SEC), q, ^{
        if (task.isRunning) [task terminate];
    });
    [task waitUntilExit];
    if (task.terminationStatus != 0) return nil;
    NSData *data = [NSData dataWithContentsOfFile:@"/tmp/quicknotch-art.bin"];
    if (data.length < 16) return nil;
    return [data base64EncodedStringWithOptions:0];
}

static void AttachMusicArt(NSString **line) {
    if (![*line containsString:@"\"art\":null"]) return;
    if (![*line containsString:@"\"srcId\":\"com.apple.Music\""]) return;
    NSString *idKey = ContentIdFromLine(*line);
    if (!idKey.length) return;
    if ([idKey isEqualToString:artContentId]) {
        if (artCacheB64 && ![idKey isEqualToString:emittedArtId]) {
            *line = [*line stringByReplacingOccurrencesOfString:@"\"art\":null"
                                                     withString:[NSString stringWithFormat:@"\"art\":\"%@\"", artCacheB64]];
        }
        return;
    }
    if (artFetchInFlight) return;
    artContentId = idKey;
    artCacheB64 = nil;
    emittedArtId = nil;
    artFetchInFlight = YES;
    NSString *requestedId = idKey;
    dispatch_async(dispatch_get_global_queue(QOS_CLASS_UTILITY, 0), ^{
        NSString *art = RunMusicArtScript();
        if ([requestedId isEqualToString:artContentId]) {
            artCacheB64 = art;
        }
        artFetchInFlight = NO;
        ArtFetched();
    });
}

static void ArtFetched(void) {
    if (artCacheB64) {
        lastEmittedKey = nil;
    }
    Poll();
}

static void EmitArtOnce(NSString **line) {
    if (![*line containsString:@"\"art\":\""]) return;
    NSString *idKey = ContentIdFromLine(*line);
    if (!idKey.length) return;
    if (![idKey isEqualToString:emittedArtId]) {
        emittedArtId = idKey;
        return;
    }
    NSRange key = [*line rangeOfString:@"\"art\":\""];
    NSUInteger start = key.location + key.length;
    NSRange closeQuote = [*line rangeOfString:@"\""
                                      options:0
                                        range:NSMakeRange(start, (*line).length - start)];
    if (closeQuote.location == NSNotFound) return;
    *line = [*line stringByReplacingCharactersInRange:
             NSMakeRange(key.location, closeQuote.location + 1 - key.location)
                                           withString:@"\"art\":null"];
}

static void RunOsa(NSArray<NSString *> *args, void (^done)(NSString *)) {
    NSTask *task = [[NSTask alloc] init];
    task.executableURL = [NSURL fileURLWithPath:@"/usr/bin/osascript"];
    task.arguments = [@[@"-l", @"JavaScript", JxaPath()] arrayByAddingObjectsFromArray:args];
    NSPipe *pipe = [NSPipe pipe];
    task.standardOutput = pipe;
    task.standardError = [NSPipe pipe];

    NSMutableData *out = [NSMutableData data];
    dispatch_queue_t q = dispatch_queue_create("quicknotch.osa", NULL);
    __block BOOL finished = NO;
    [pipe.fileHandleForReading setReadabilityHandler:^(NSFileHandle *fh) {
        NSData *d = [fh availableData];
        if (d.length) {
            dispatch_async(q, ^{ [out appendData:d]; });
        } else {
            [fh setReadabilityHandler:nil];
        }
    }];

    dispatch_async(dispatch_get_global_queue(QOS_CLASS_USER_INITIATED, 0), ^{
        NSError *err = nil;
        BOOL started = [task launchAndReturnError:&err];
        if (!started) {
            dispatch_async(getEmitQueue(), ^{ done(nil); });
            return;
        }
        dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 5 * NSEC_PER_SEC),
                       dispatch_get_global_queue(QOS_CLASS_USER_INITIATED, 0), ^{
            if (task.isRunning && !finished) [task terminate];
        });
        [task waitUntilExit];
        [pipe.fileHandleForReading setReadabilityHandler:nil];
        dispatch_async(q, ^{
            NSString *text = [[NSString alloc] initWithData:out encoding:NSUTF8StringEncoding];
            finished = YES;
            dispatch_async(getEmitQueue(), ^{ done(text); });
        });
    });
}

static void Emit(NSString *line) {
    printf("%s\n", line.UTF8String);
    fflush(stdout);
}

static volatile BOOL pollInFlight;

static void Poll(void) {
    if (pollInFlight) return;
    pollInFlight = YES;
    RunOsa(@[ @"get" ], ^(NSString *output) {
        pollInFlight = NO;
        if (!output) return;
        NSString *line = nil;
        for (NSString *part in [output componentsSeparatedByString:@"\n"]) {
            NSString *t = [part stringByTrimmingCharactersInSet:
                           [NSCharacterSet whitespaceAndNewlineCharacterSet]];
            if (t.length && [t characterAtIndex:0] == '{') { line = t; break; }
        }
        if (!line) return;
        AttachMusicArt(&line);
        EmitArtOnce(&line);
        if ([line isEqualToString:lastEmittedKey]) return;
        lastEmittedKey = line;
        Emit(line);
    });
}

static void HeartbeatTimer(void) {
    NSTimer *timer = [NSTimer timerWithTimeInterval:2.0 repeats:YES block:^(NSTimer *t) {
        (void)t;
        Poll();
    }];
    [[NSRunLoop mainRunLoop] addTimer:timer forMode:NSRunLoopCommonModes];
}

static int SendCommand(NSString *name) {
    if ([name hasPrefix:@"seek:"]) {
        double seconds = [[name substringFromIndex:5] doubleValue];
        typedef void (*SetElapsedTimeFn)(double);
        typedef void (*GetNowPlayingPIDFn)(dispatch_queue_t, void (^)(int));
        static SetElapsedTimeFn setElapsedTime = NULL;
        static GetNowPlayingPIDFn getNowPlayingPID = NULL;
        static dispatch_once_t onceToken;
        dispatch_once(&onceToken, ^{
            void *handle = dlopen(
                "/System/Library/PrivateFrameworks/MediaRemote.framework/MediaRemote",
                RTLD_NOW);
            if (handle != NULL) {
                setElapsedTime = (SetElapsedTimeFn)dlsym(handle, "MRMediaRemoteSetElapsedTime");
                getNowPlayingPID =
                    (GetNowPlayingPIDFn)dlsym(handle, "MRMediaRemoteGetNowPlayingApplicationPID");
            }
        });
        if (setElapsedTime == NULL) return 1;
        setElapsedTime(seconds);
        if (getNowPlayingPID != NULL) {
            dispatch_semaphore_t sem = dispatch_semaphore_create(0);
            dispatch_queue_t queue = dispatch_queue_create("quicknotch.seek", NULL);
            getNowPlayingPID(queue, ^(int pid) {
                (void)pid;
                dispatch_semaphore_signal(sem);
            });
            dispatch_semaphore_wait(
                sem, dispatch_time(DISPATCH_TIME_NOW, 1500 * NSEC_PER_MSEC));
        } else {
            [NSThread sleepForTimeInterval:0.35];
        }
        return 0;
    }
    NSInteger id_ = NSNotFound;
    if ([name isEqualToString:@"toggleplaypause"]) id_ = MRCommandTogglePlayPause;
    else if ([name isEqualToString:@"nexttrack"]) id_ = MRCommandNextTrack;
    else if ([name isEqualToString:@"previoustrack"]) id_ = MRCommandPreviousTrack;
    if (id_ == NSNotFound) {
        fprintf(stderr, "nowplaying-bridge: unknown command %s\n", name.UTF8String);
        return 2;
    }
    __block BOOL ok = NO;
    dispatch_semaphore_t sem = dispatch_semaphore_create(0);
    RunOsa(@[ @"cmd", [NSString stringWithFormat:@"%ld", (long)id_] ], ^(NSString *output) {
        ok = output != nil && [output containsString:@"\"ok\""];
        dispatch_semaphore_signal(sem);
    });
    dispatch_semaphore_wait(sem, dispatch_time(DISPATCH_TIME_NOW, 8 * NSEC_PER_SEC));
    return ok ? 0 : 1;
}

int main(int argc, const char *argv[]) {
    @autoreleasepool {
        if (argc >= 3 && strcmp(argv[1], "--cmd") == 0) {
            return SendCommand([NSString stringWithUTF8String:argv[2]]);
        }

        signal(SIGPIPE, SIG_IGN);
        JxaPath();
        ArmOrphanWatchdog();
        Poll();
        HeartbeatTimer();
        [[NSRunLoop mainRunLoop] run];
    }
    return 0;
}