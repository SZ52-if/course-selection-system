@REM Maven Wrapper for Windows
@setlocal
@set MAVEN_PROJECTBASEDIR=%CD%
@if not "%JAVA_HOME%"=="" set "JAVACMD=%JAVA_HOME%\bin\java.exe"
@if "%JAVACMD%"=="" set JAVACMD=java
@set "CLASSWORLDS_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain"
"%JAVACMD%" -classpath "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar" %CLASSWORLDS_LAUNCHER% %MAVEN_CONFIG% %*
@endlocal
