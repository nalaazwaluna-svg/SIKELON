#!/bin/sh
# Membangun dist/SIKELON.jar dari folder src. Jalankan dari folder utama proyek.
set -e
rm -rf build/classes
mkdir -p build/classes dist
javac --release 17 -encoding UTF-8 -d build/classes $(find src -name "*.java")
jar cfm dist/SIKELON.jar manifest.txt -C build/classes .
echo "Selesai: dist/SIKELON.jar"
echo "Jalankan: java -jar dist/SIKELON.jar   (butuh lib/mysql-connector-j.jar di folder proyek)"
