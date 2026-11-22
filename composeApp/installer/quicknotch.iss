; QuickNotch Windows installer (Inno Setup).
;
; This is a bootstrapper, not a second product: it shows the welcome, license
; and desktop-shortcut pages, then hands the actual install to the jpackage MSI
; (the same MSI the in-app updater uses). Keeping the MSI as the installed
; product means Add/Remove Programs, silent updates and the upgrade UUID stay
; exactly where they were.
;
; Build with:
;   ISCC.exe /DMyAppVersion=2.2.0 /DMyMsi=<path> /DMyOutputDir=<dir> ^
;            /DMyLicense=<LICENSE> /DMyIcon=<quicknotch.ico> quicknotch.iss

#ifndef MyAppVersion
  #define MyAppVersion "0.0.0"
#endif
#ifndef MyMsi
  #error MyMsi must point at the jpackage MSI
#endif
#ifndef MyOutputDir
  #define MyOutputDir "."
#endif
#ifndef MyLicense
  #define MyLicense "..\..\LICENSE"
#endif
#ifndef MyIcon
  #define MyIcon "..\quicknotch.ico"
#endif

#define MyAppName "QuickNotch"
#define MyAppPublisher "VelocityApps"
#define MyAppURL "https://github.com/StarkDroid/QuickNotch"
#define MyAppExeName "QuickNotch.exe"
#define MyMsiName "QuickNotch-" + MyAppVersion + ".msi"

[Setup]
AppId=QuickNotch.Bootstrapper
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppVerName={#MyAppName} {#MyAppVersion}
AppPublisher={#MyAppPublisher}
AppPublisherURL={#MyAppURL}
AppSupportURL={#MyAppURL}
AppUpdatesURL={#MyAppURL}/releases
DefaultDirName={autopf}\QuickNotch
DisableDirPage=yes
DisableProgramGroupPage=yes
DisableWelcomePage=no
LicenseFile={#MyLicense}
SetupIconFile={#MyIcon}
Uninstallable=no
CreateUninstallRegKey=no
CloseApplications=yes
CloseApplicationsFilter={#MyAppExeName}
OutputDir={#MyOutputDir}
OutputBaseFilename=QuickNotch-{#MyAppVersion}-setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
PrivilegesRequired=admin
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible

[Tasks]
Name: "desktopicon"; Description: "Create a &desktop shortcut"; GroupDescription: "Additional icons:"; Flags: checkedonce

[Files]
Source: "{#MyMsi}"; DestDir: "{tmp}"; DestName: "{#MyMsiName}"; Flags: deleteafterinstall

[Run]
Filename: "{autopf}\QuickNotch\{#MyAppExeName}"; Description: "Launch QuickNotch"; Flags: nowait postinstall skipifsilent; Check: AppInstalled

[Messages]
WelcomeLabel1=Welcome to the [name] Setup Wizard
WelcomeLabel2=This will install [name/ver] on your computer.%n%nQuickNotch is a floating notch and dock app launcher: pinned apps, live media, system rings, weather and calendar, always a glance away.

[Code]
function AppInstalled: Boolean;
begin
  Result := FileExists(ExpandConstant('{autopf}\QuickNotch\{#MyAppExeName}'));
end;

procedure CurStepChanged(CurStep: TSetupStep);
var
  MsiPath: String;
  ResultCode: Integer;
begin
  if CurStep = ssPostInstall then
  begin
    MsiPath := ExpandConstant('{tmp}\{#MyMsiName}');
    if not Exec(
      'msiexec.exe',
      '/i "' + MsiPath + '" /qn /norestart',
      '',
      SW_HIDE,
      ewWaitUntilTerminated,
      ResultCode
    ) then
    begin
      MsgBox('Could not start the QuickNotch installer.', mbError, MB_OK);
      exit;
    end;
    if (ResultCode <> 0) and (ResultCode <> 3010) then
    begin
      DeleteFile(ExpandConstant('{autodesktop}\QuickNotch.lnk'));
      MsgBox(
        'QuickNotch setup failed (MSI exit code ' + IntToStr(ResultCode) + ').',
        mbError,
        MB_OK
      );
    end
    else if not WizardIsTaskSelected('desktopicon') then
      // The MSI created the shortcut so its uninstall owns it; honour an
      // unchecked task by removing it now.
      DeleteFile(ExpandConstant('{autodesktop}\QuickNotch.lnk'));
  end;
end;
