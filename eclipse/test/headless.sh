#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
root=$PWD
cfg=$root/build/config
pool=$ECLIPSE_PLUGINS
mkdir -p "$cfg/org.eclipse.equinox.simpleconfigurator" build/test
sed 's/^ org.eclipse.swt$/ org.eclipse.swt, org.eclipse.equinox.app/' META-INF/MANIFEST.MF > build/test/MANIFEST.MF
sed 's@</plugin>@<extension id="test" point="org.eclipse.core.runtime.applications"><application><run class="lab.names.Smoke"/></application></extension></plugin>@' plugin.xml > build/test/plugin.xml
javac --release 17 -proc:none -cp "$pool/*:build/classes" -d build/test test/Smoke.java
jar cfm build/test.jar build/test/MANIFEST.MF -C build/classes . -C build/test plugin.xml -C build/test lab
cp "$ECLIPSE_HOME/configuration/org.eclipse.equinox.simpleconfigurator/bundles.info" "$cfg/org.eclipse.equinox.simpleconfigurator/"
printf '\nlab.names,1.0.0,file:%s/build/test.jar,4,false\n' "$root" >> "$cfg/org.eclipse.equinox.simpleconfigurator/bundles.info"
cat > "$cfg/config.ini" <<END
osgi.framework=file:$(echo "$pool"/org.eclipse.osgi_[0-9]*.jar)
osgi.bundles=reference:file:$(echo "$pool"/org.eclipse.equinox.simpleconfigurator_[0-9]*.jar)@1:start
osgi.bundles.defaultStartLevel=4
osgi.configuration.cascaded=false
END
"$JVM" -XstartOnFirstThread -jar "$ECLIPSE_HOME"/plugins/org.eclipse.equinox.launcher_*.jar -configuration "$cfg" -data "$root/build/test-workspace" -clean -consoleLog -application lab.names.test -nosplash
