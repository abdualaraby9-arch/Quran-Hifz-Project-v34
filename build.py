import os, zipfile, shutil, subprocess, glob, sys
ROOT=os.path.dirname(os.path.abspath(__file__))
# v31: نسخة صريحة إلزامية وفحص أصول قبل أي بناء (APK أقدم ما يثبتش فوق الجديد)
if not os.environ.get("VERSION_CODE") or not os.environ.get("VERSION_NAME"):
    print("ERROR: VERSION_CODE and VERSION_NAME are required"); sys.exit(2)
_assets=os.environ.get("ASSETS_DIR",f"{ROOT}/app/src/main/assets")
_model=os.path.join(_assets,"quran-ctc2.bin")
if not os.path.isfile(_model) or os.path.getsize(_model)!=36081686:
    print("ERROR: quran-ctc2.bin missing/wrong size in",_assets); sys.exit(2)
print("VERSION",os.environ["VERSION_CODE"],os.environ["VERSION_NAME"],"ASSETS",_assets)
BT=os.environ.get("ANDROID_BUILD_TOOLS","")
if not BT: print("ERROR: set ANDROID_BUILD_TOOLS to Android SDK build-tools dir"); sys.exit(2)
AJAR=os.environ.get("ANDROID_JAR","")
if not AJAR: print("ERROR: set ANDROID_JAR to platforms/android-33/android.jar"); sys.exit(2)
JAVA=os.path.join(os.environ.get("JAVA_HOME",""),"bin") if os.environ.get("JAVA_HOME") else ""
WORK=f"{ROOT}/build"; shutil.rmtree(WORK,ignore_errors=True)
os.makedirs(WORK+"/classes"); os.makedirs(WORK+"/dex"); os.makedirs(WORK+"/gen")
def run(cmd):
    print("+"," ".join(cmd[:8]))
    r=subprocess.run(cmd,capture_output=True,text=True,env={**os.environ,'PATH':(JAVA+':'+os.environ['PATH']) if JAVA else os.environ['PATH']})
    if r.returncode!=0:
        print(r.stdout[-3000:]); print(r.stderr[-3000:]); sys.exit(1)
    return r
# whisper aar
aar=f"{ROOT}/deps/whisper-android.aar"
dest=f"{WORK}/whisper"; os.makedirs(dest)
with zipfile.ZipFile(aar) as z: z.extractall(dest)
run([f"{BT}/aapt2","compile","--dir",f"{ROOT}/app/src/main/res","-o",f"{WORK}/res.zip"])
run([f"{BT}/aapt2","link","-o",f"{WORK}/base.apk","-I",AJAR,
     "--manifest",f"{ROOT}/app/src/main/AndroidManifest.xml",
     "-A",os.environ.get("ASSETS_DIR",f"{ROOT}/app/src/main/assets"),
     "--min-sdk-version","26","--target-sdk-version","33",
     "--version-code",os.environ.get("VERSION_CODE","15"),"--version-name",os.environ.get("VERSION_NAME","15.0"),"--java",f"{WORK}/gen",f"{WORK}/res.zip"])
ortdest=f"{WORK}/ort"; os.makedirs(ortdest)
with zipfile.ZipFile(f"{ROOT}/deps/ort-android.aar") as z: z.extractall(ortdest)
sources=glob.glob(f"{ROOT}/app/src/main/java/**/*.java",recursive=True)+glob.glob(f"{WORK}/gen/**/*.java",recursive=True)
cp=AJAR+":"+dest+"/classes.jar"+":"+ortdest+"/classes.jar"
run([(f"{JAVA}/javac" if JAVA else "javac"),"-source","8","-target","8","-encoding","UTF-8","-cp",cp,"-d",f"{WORK}/classes"]+sources)
classfiles=glob.glob(f"{WORK}/classes/**/*.class",recursive=True)
run([f"{BT}/d8","--lib",AJAR,"--min-api","26","--output",f"{WORK}/dex"]+classfiles+[dest+"/classes.jar",ortdest+"/classes.jar"])
unsigned=f"{WORK}/unsigned.apk"
with zipfile.ZipFile(f"{WORK}/base.apk") as base, zipfile.ZipFile(unsigned,'w') as out:
    names=base.namelist(); order=[]
    if 'AndroidManifest.xml' in names: order.append('AndroidManifest.xml')
    order+=sorted(n for n in names if n.startswith('res/') and n.endswith('.png'))
    if 'resources.arsc' in names: order.append('resources.arsc')
    order+=[n for n in names if n not in order]
    for n in order:
        comp=zipfile.ZIP_STORED if (n=='resources.arsc' or (n.startswith('res/') and n.endswith('.png'))) else zipfile.ZIP_DEFLATED
        out.writestr(zipfile.ZipInfo(n),base.read(n),compress_type=comp)
    for dex in sorted(glob.glob(f"{WORK}/dex/*.dex")):
        out.write(dex,os.path.basename(dex),compress_type=zipfile.ZIP_DEFLATED)
    exclude_libs=set(os.environ.get("EXCLUDE_LIBS","").split(","))-{""}
    for so in glob.glob(dest+"/jni/arm64-v8a/*.so")+glob.glob(ortdest+"/jni/arm64-v8a/*.so"):
        if os.path.basename(so) in exclude_libs: continue
        out.write(so,"lib/arm64-v8a/"+os.path.basename(so),compress_type=zipfile.ZIP_DEFLATED,compresslevel=9)
run([f"{BT}/zipalign","-f","-p","4",unsigned,f"{WORK}/aligned.apk"])
OUT=os.environ.get("OUT_APK",f"{ROOT}/Quran-Hifz-Tasmee.apk")
KS=os.environ.get("KEYSTORE","")
if KS:
    ks_pass=os.environ.get("KEYSTORE_PASSWORD",""); key_pass=os.environ.get("KEY_PASSWORD",ks_pass)
    if not ks_pass: print("ERROR: set KEYSTORE_PASSWORD (and KEY_PASSWORD if different)"); sys.exit(2)
    run([f"{BT}/apksigner","sign","--ks",KS,"--ks-pass","pass:"+ks_pass,"--key-pass","pass:"+key_pass,
         "--v1-signing-enabled","false","--v2-signing-enabled","true","--v3-signing-enabled","true",
         "--out",OUT,f"{WORK}/aligned.apk"])
else:
    print("No KEYSTORE env set: leaving unsigned aligned APK at OUT (sign it with your own keystore)")
    shutil.copyfile(f"{WORK}/aligned.apk",OUT)
print("OUT",OUT,os.path.getsize(OUT))
