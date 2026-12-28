
#import <Foundation/Foundation.h>
#import <CoreAudio/CoreAudio.h>
#import <notify.h>
#include <unistd.h>

static void ArmOrphanWatchdog(void) {
    NSTimer *timer = [NSTimer timerWithTimeInterval:1.0 repeats:YES block:^(NSTimer *__unused t) {
        if (getppid() == 1) exit(0);
    }];
    [[NSRunLoop mainRunLoop] addTimer:timer forMode:NSRunLoopCommonModes];
}

static volatile BOOL changeInFlight;

static void EmitChange(const char *kind) {
    if (changeInFlight) return;
    changeInFlight = YES;
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 500 * NSEC_PER_MSEC),
                   dispatch_get_global_queue(QOS_CLASS_BACKGROUND, 0), ^{
        changeInFlight = NO;
    });
    printf("%s\n", kind);
    fflush(stdout);
}


static dispatch_queue_t GetAudioQueue(void) {
    static dispatch_queue_t q;
    static dispatch_once_t once;
    dispatch_once(&once, ^{
        q = dispatch_queue_create("quicknotch.audiowatch", NULL);
    });
    return q;
}

static void ObserveAudioProperty(AudioObjectPropertyAddress addr) {
    AudioObjectAddPropertyListenerBlock(
        kAudioObjectSystemObject, &addr, GetAudioQueue(),
        ^(UInt32 n, const AudioObjectPropertyAddress *a) {
            (void)n; (void)a;
            EmitChange("AUDIO");
        });
}


static void ObserveDistributed(NSString *name) {
    [[NSDistributedNotificationCenter defaultCenter]
        addObserverForName:name
                    object:nil
                        queue:[NSOperationQueue mainQueue]
                usingBlock:^(NSNotification *__unused note) {
                    EmitChange("BT");
                }];
}

static void ObserveDarwin(const char *name) {
    __attribute__((unused)) int token = 0;
    notify_register_dispatch(name, &token,
                             dispatch_get_global_queue(QOS_CLASS_BACKGROUND, 0),
                             ^(int __unused tokenValue) {
        EmitChange("BT");
    });
}

int main(int argc, const char *argv[]) {
    (void)argc; (void)argv;
    @autoreleasepool {
        signal(SIGPIPE, SIG_IGN);
        ArmOrphanWatchdog();

        AudioObjectPropertyAddress outAddr = {
            kAudioHardwarePropertyDefaultOutputDevice,
            kAudioObjectPropertyScopeGlobal,
            kAudioObjectPropertyElementMain
        };
        AudioObjectPropertyAddress sysOutAddr = {
            kAudioHardwarePropertyDefaultSystemOutputDevice,
            kAudioObjectPropertyScopeGlobal,
            kAudioObjectPropertyElementMain
        };
        AudioObjectPropertyAddress devAddr = {
            kAudioHardwarePropertyDevices,
            kAudioObjectPropertyScopeGlobal,
            kAudioObjectPropertyElementMain
        };
        ObserveAudioProperty(outAddr);
        ObserveAudioProperty(sysOutAddr);
        ObserveAudioProperty(devAddr);

        ObserveDistributed(@"com.apple.bluetooth.device-connected");
        ObserveDistributed(@"com.apple.bluetooth.device-disconnected");
        ObserveDistributed(@"com.apple.bluetooth.device-changed");
        ObserveDarwin("com.apple.bluetooth.device-connected");
        ObserveDarwin("com.apple.bluetooth.device-disconnected");
        ObserveDarwin("com.apple.bluetooth.device-changed");

        [[NSRunLoop mainRunLoop] run];
    }
    return 0;
}