SQLITE DRIVER - put the JAR in THIS folder
==========================================

Outfitly stores its data in SQLite. Java talks to SQLite through a driver, which is one JAR file.

1. Download this file (it is about 13 MB):

   https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.41.2.2/sqlite-jdbc-3.41.2.2.jar

   (Same file on GitHub: https://github.com/xerial/sqlite-jdbc/releases/tag/3.41.2.2 )

2. Copy  sqlite-jdbc-3.41.2.2.jar  into this lib folder (keep the file name exactly).

3. In Eclipse: right-click the project > Refresh (F5), then Project > Clean...

The project's .classpath already points to lib/sqlite-jdbc-3.41.2.2.jar, so nothing else is needed.

If you downloaded a different version
-------------------------------------
Right-click the project > Build Path > Configure Build Path > Libraries > Classpath.
Remove the red sqlite-jdbc entry, click "Add JARs...", choose your jar in the lib folder.
(Versions 3.42 and newer also need slf4j-api-1.7.36.jar next to them. 3.41.2.2 does not.)
