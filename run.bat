@echo off
chcp 65001 >nul
echo Cookie demo іске қосылып жатыр (алғашқы рет бірнеше минут алуы мүмкін)...
call mvn -q compile exec:java
