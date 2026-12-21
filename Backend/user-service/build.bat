@echo off
set JAVA_HOME=C:\Users\asus\.jdks\openjdk-21.0.2
set PATH=%JAVA_HOME%\bin;C:\Users\asus\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin;%PATH%
cd /d "c:\Users\asus\Desktop\Mircroservice Project\user-service"
mvn compile > compile.log 2>&1
echo COMPILE_EXIT=%ERRORLEVEL% >> compile.log
mvn test -Dspring.profiles.active=test > test.log 2>&1
echo TEST_EXIT=%ERRORLEVEL% >> test.log
