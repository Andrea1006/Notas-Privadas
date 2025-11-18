@echo off
echo Starting Notas Privadas Seguras Application...
echo.
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dnet.bytebuddy.experimental=true --enable-native-access=ALL-UNNAMED"
