# LV10 class index (javap dumps)

Per-class bytecode dumps are in `javap/` mirroring package paths.
Generated from the original AAR classes.jar with javatools (pure-Python javap).

## Packages

| package | classes | instructions |
|---|---:|---:|
| top/bienvenido/date_24323 | 395 | 45472 |
| top/bienvenido/mundo/manifest | 101 | 1027 |
| net_62v/external | 9 | 934 |
| top/bienvenido/mundo/common/reflection | 8 | 72 |
| top/bienvenido/mundo/common/ext | 5 | 83 |
| top/bienvenido/mundo/common/initialize | 3 | 762 |
| top/bienvenido/mundo/supervisor | 1 | 38 |

## Public API (net_62v.external)

- `net_62v.external.IMundoProcessCallback.onCreate(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.IMundoProcessCallback.onCreate(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.IMundoProcessCallback.onInitialized()V`
- `net_62v.external.IMundoProcessCallback.shouldInterpretFacebookBrowser()Z`
- `net_62v.external.MetaActivationManager.<init>()V`
- `net_62v.external.MetaActivationManager.activateSdk(Ljava/lang/String;)V`
- `net_62v.external.MetaActivationManager.changeRemoteServerUrl(Ljava/lang/String;)V`
- `net_62v.external.MetaActivationManager.getActivationMessage()Ljava/lang/String;`
- `net_62v.external.MetaActivationManager.getActivationStatus()Z`
- `net_62v.external.MetaActivityManager.<init>()V`
- `net_62v.external.MetaActivityManager.acquirePreloadNextProcess()V`
- `net_62v.external.MetaActivityManager.broadcastIntentAsUser(Landroid/content/Intent;I)I`
- `net_62v.external.MetaActivityManager.broadcastIntentAsUser(Landroid/content/Intent;Ljava/lang/String;)I`
- `net_62v.external.MetaActivityManager.finishApplicationActivity(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.getRunningAppInfoByPid(I)[Ljava/lang/String;`
- `net_62v.external.MetaActivityManager.getRunningProcessInfo(Ljava/lang/String;)Ljava/util/List;`
- `net_62v.external.MetaActivityManager.initialize(Landroid/content/Context;)V`
- `net_62v.external.MetaActivityManager.isAppRunning(Ljava/lang/String;)Z`
- `net_62v.external.MetaActivityManager.isAppRunning(Ljava/lang/String;I)Z`
- `net_62v.external.MetaActivityManager.isAppRunning(Ljava/lang/String;Ljava/lang/String;)Z`
- `net_62v.external.MetaActivityManager.killAllApps()V`
- `net_62v.external.MetaActivityManager.killAppByPkg(ILjava/lang/String;)V`
- `net_62v.external.MetaActivityManager.killAppByPkg(Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.killAppByPkg(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchActivityExistingAppProcess(Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchActivityExistingAppProcess(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchApp(ILjava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchApp(Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchApp(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchAppWithSplash(Landroid/content/Context;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchAppWithSplash(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchExistingApp(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.launchIntent(Landroid/content/Intent;)V`
- `net_62v.external.MetaActivityManager.launchIntent(Landroid/content/Intent;I)V`
- `net_62v.external.MetaActivityManager.launchIntent(Landroid/content/Intent;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.obtainSplashLaunchIntent(ILjava/lang/String;Landroid/content/Context;)Landroid/content/Intent;`
- `net_62v.external.MetaActivityManager.obtainSplashLaunchIntent(Ljava/lang/String;Landroid/content/Context;)Landroid/content/Intent;`
- `net_62v.external.MetaActivityManager.obtainSplashLaunchIntent(Ljava/lang/String;Ljava/lang/String;Landroid/content/Context;)Landroid/content/Intent;`
- `net_62v.external.MetaActivityManager.setAppProxyUri(Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.setAppProxyUri(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaActivityManager.startService(Landroid/content/Intent;I)V`
- `net_62v.external.MetaActivityManager.startService(Landroid/content/Intent;Ljava/lang/String;)V`
- `net_62v.external.MetaApplicationInstaller.<init>()V`
- `net_62v.external.MetaApplicationInstaller.cloneApp(Ljava/lang/String;)I`
- `net_62v.external.MetaApplicationInstaller.cloneApp(Ljava/lang/String;Ljava/lang/String;)I`
- `net_62v.external.MetaApplicationInstaller.convertResultToString(I)Ljava/lang/String;`
- `net_62v.external.MetaApplicationInstaller.installAppByPath(Ljava/lang/String;)I`
- `net_62v.external.MetaApplicationInstaller.installAppByPathAndMove(Ljava/lang/String;)I`
- `net_62v.external.MetaApplicationInstaller.installAppsByPath(Ljava/lang/String;)I`
- `net_62v.external.MetaApplicationInstaller.installAppsByPathAndMove(Ljava/lang/String;)I`
- `net_62v.external.MetaCore.<init>()V`
- `net_62v.external.MetaCore.addServiceInterpreter(Ljava/lang/String;Ljava/lang/String;Ljava/lang/reflect/InvocationHandler;)Ljava/lang/reflect/InvocationHandler;`
- `net_62v.external.MetaCore.attachMetaBase(Landroid/content/Context;)V`
- `net_62v.external.MetaCore.clearAllCrashLogFiles()V`
- `net_62v.external.MetaCore.enableCrashReport()V`
- `net_62v.external.MetaCore.getHostContext()Landroid/content/Context;`
- `net_62v.external.MetaCore.obtainAllCrashLogs()[Ljava/io/File;`
- `net_62v.external.MetaCore.registerCoreCallback(Ljava/lang/Runnable;)V`
- `net_62v.external.MetaCore.setProcessLifecycleCallback(Lnet_62v/external/IMundoProcessCallback;)V`
- `net_62v.external.MetaCore.赋能(Ljava/lang/Runnable;)V`
- `net_62v.external.MetaPackageManager.<init>()V`
- `net_62v.external.MetaPackageManager.acquireObtainAppSplash()V`
- `net_62v.external.MetaPackageManager.acquireReleaseAppSplash()V`
- `net_62v.external.MetaPackageManager.cleanPackageDataAsUser(Ljava/lang/String;I)V`
- `net_62v.external.MetaPackageManager.cleanPackageDataAsUser(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaPackageManager.createEmptyUser(Ljava/lang/String;I)V`
- `net_62v.external.MetaPackageManager.createEmptyUser(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaPackageManager.createEmptyUserById(Ljava/lang/String;)V`
- `net_62v.external.MetaPackageManager.deleteAllAppCache()V`
- `net_62v.external.MetaPackageManager.deleteAppCache(Ljava/lang/String;)V`
- `net_62v.external.MetaPackageManager.fixInternalAppAndReinstall(Ljava/lang/String;)Z`
- `net_62v.external.MetaPackageManager.getApplicationInfo(Ljava/lang/String;)Landroid/content/pm/ApplicationInfo;`
- `net_62v.external.MetaPackageManager.getInnerAppPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;`
- `net_62v.external.MetaPackageManager.getInstalledApplicationInfos()Ljava/util/List;`
- `net_62v.external.MetaPackageManager.getInstalledInnerApps()Ljava/util/List;`
- `net_62v.external.MetaPackageManager.getInstalledPackageInfos()Ljava/util/List;`
- `net_62v.external.MetaPackageManager.getInstalledUserId(Ljava/lang/String;)[I`
- `net_62v.external.MetaPackageManager.getInstalledUserName(Ljava/lang/String;)[Ljava/lang/String;`
- `net_62v.external.MetaPackageManager.getLaunchIntent(Ljava/lang/String;)Landroid/content/Intent;`
- `net_62v.external.MetaPackageManager.getLaunchIntentForPackage(Landroid/content/Intent;)Landroid/content/Intent;`
- `net_62v.external.MetaPackageManager.getPackageInfo(Ljava/lang/String;)Landroid/content/pm/PackageInfo;`
- `net_62v.external.MetaPackageManager.getReceiverInfo(Landroid/content/ComponentName;)Landroid/content/pm/ActivityInfo;`
- `net_62v.external.MetaPackageManager.isAppInstalledAsInternal(Ljava/lang/String;)Z`
- `net_62v.external.MetaPackageManager.isAppSplashExists(Ljava/lang/String;)Z`
- `net_62v.external.MetaPackageManager.isInnerAppInstalled(Ljava/lang/String;)Z`
- `net_62v.external.MetaPackageManager.queryIntentActivities(Landroid/content/Intent;Ljava/lang/String;I)Ljava/util/List;`
- `net_62v.external.MetaPackageManager.queryIntentProviders(Landroid/content/Intent;Ljava/lang/String;I)Ljava/util/List;`
- `net_62v.external.MetaPackageManager.queryIntentReceivers(Landroid/content/Intent;Ljava/lang/String;I)Ljava/util/List;`
- `net_62v.external.MetaPackageManager.queryIntentServices(Landroid/content/Intent;Ljava/lang/String;I)Ljava/util/List;`
- `net_62v.external.MetaPackageManager.reloadAllApps()V`
- `net_62v.external.MetaPackageManager.resolveActivityInfo(Landroid/content/ComponentName;)Landroid/content/pm/ActivityInfo;`
- `net_62v.external.MetaPackageManager.resolveActivityInfo(Landroid/content/Intent;)Landroid/content/pm/ActivityInfo;`
- `net_62v.external.MetaPackageManager.resolveIntentActivity(Landroid/content/Intent;)Landroid/content/pm/ActivityInfo;`
- `net_62v.external.MetaPackageManager.uninstallAppFully(Ljava/lang/String;)V`
- `net_62v.external.MetaPackageManager.waitForBackgroundScanner()V`
- `net_62v.external.MetaStorageManager.<init>()V`
- `net_62v.external.MetaStorageManager.addExternalRedirectRules(Ljava/lang/String;Ljava/lang/String;)V`
- `net_62v.external.MetaStorageManager.obtainAppDataDir(Ljava/lang/String;I)Ljava/io/File;`
- `net_62v.external.MetaStorageManager.obtainAppDataDir(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;`
- `net_62v.external.MetaStorageManager.obtainAppExternalStorageDir(Ljava/lang/String;)Ljava/lang/String;`
- `net_62v.external.MetaStorageManager.setExternalRootDirectory(Ljava/lang/String;)V`
- `net_62v.external.抓手.<init>(Ljava/lang/reflect/InvocationHandler;)V`
- `net_62v.external.抓手.赋能(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;`
- `net_62v.external.赋能.<init>(Lnet_62v/external/IMundoProcessCallback;)V`

## Largest classes by instruction count

- top/bienvenido/date_24323/公关.class — 2877 insns
- top/bienvenido/date_24323/边界.class — 1783 insns
- top/bienvenido/date_24323/合力.class — 1659 insns
- top/bienvenido/date_24323/段位.class — 1585 insns
- top/bienvenido/date_24323/格局.class — 1392 insns
- top/bienvenido/date_24323/召回.class — 1360 insns
- top/bienvenido/date_24323/共享.class — 1232 insns
- top/bienvenido/date_24323/预判.class — 1089 insns
- top/bienvenido/date_24323/进化.class — 1077 insns
- top/bienvenido/date_24323/覆盖.class — 965 insns
- top/bienvenido/date_24323/高地.class — 766 insns
- top/bienvenido/date_24323/优秀.class — 682 insns
- top/bienvenido/date_24323/曝光.class — 665 insns
- top/bienvenido/date_24323/构筑.class — 649 insns
- top/bienvenido/date_24323/授权.class — 575 insns
- top/bienvenido/date_24323/年框.class — 546 insns
- top/bienvenido/mundo/common/initialize/Sm3.class — 484 insns
- top/bienvenido/date_24323/开场子.class — 467 insns
- top/bienvenido/mundo/manifest/MundoIntermediary.class — 453 insns
- top/bienvenido/date_24323/感恩.class — 448 insns

## Native libraries (JNI exports)

### libmundoproxy.so (16514296 bytes, 0 Java_* strings)

### libixord1fyrx8dy.so (1154352 bytes, 0 Java_* strings)

