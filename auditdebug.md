Windows PowerShell
Copyright (C) Microsoft Corporation. All rights reserved.

Install the latest PowerShell for new features and improvements! https://aka.ms/PSWindows

PS C:\Users\HP\Documents\SpringBootPOSV2\backend> .\mvnw.cmd clean compile
[INFO] Scanning for projects...
[INFO]
[INFO] -------------------< com.zirocraft:billingsoftware >--------------------
[INFO] Building billingsoftware 0.0.1-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO]
[INFO] --- clean:3.4.1:clean (default-clean) @ billingsoftware ---
[INFO] Deleting C:\Users\HP\Documents\SpringBootPOSV2\backend\target
[INFO]
[INFO] --- resources:3.3.1:resources (default-resources) @ billingsoftware ---
[INFO] Copying 1 resource from src\main\resources to target\classes
[INFO] Copying 9 resources from src\main\resources to target\classes
[INFO]
[INFO] --- compiler:3.13.0:compile (default-compile) @ billingsoftware ---
[INFO] Recompiling the module because of changed source code.
[INFO] Compiling 94 source files with javac [debug parameters release 21] to target\classes
[WARNING] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/main/java/com/zirocraft/billingsoftware/entity/StoreEntity.java:[47,18] @SuperBuilder will ignore the initializing expression entirely. If you want the initializing expression to serve as default, add @Builder.Default. If it is not supposed to be settable during building, make the field final.
[INFO] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/main/java/com/zirocraft/billingsoftware/config/SecurityConfig.java: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\SecurityConfig.java uses or overrides a deprecated API.
[INFO] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/main/java/com/zirocraft/billingsoftware/config/SecurityConfig.java: Recompile with -Xlint:deprecation for details.
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  9.551 s
[INFO] Finished at: 2026-09-22T00:52:50+07:00
[INFO] ------------------------------------------------------------------------
PS C:\Users\HP\Documents\SpringBootPOSV2\backend> ./mvnw clean test -X
Apache Maven 3.9.6 (bc0240f3c744dd6b6ec2920b3cd08dcc295161ae)
Maven home: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476
Java version: 21.0.6, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
[DEBUG] Created new class realm maven.api
[DEBUG] Importing foreign packages into class realm maven.api
[DEBUG]   Imported: javax.annotation.* < plexus.core
[DEBUG]   Imported: javax.annotation.security.* < plexus.core
[DEBUG]   Imported: javax.inject.* < plexus.core
[DEBUG]   Imported: org.apache.maven.* < plexus.core
[DEBUG]   Imported: org.apache.maven.artifact < plexus.core
[DEBUG]   Imported: org.apache.maven.classrealm < plexus.core
[DEBUG]   Imported: org.apache.maven.cli < plexus.core
[DEBUG]   Imported: org.apache.maven.configuration < plexus.core
[DEBUG]   Imported: org.apache.maven.exception < plexus.core
[DEBUG]   Imported: org.apache.maven.execution < plexus.core
[DEBUG]   Imported: org.apache.maven.execution.scope < plexus.core
[DEBUG]   Imported: org.apache.maven.graph < plexus.core
[DEBUG]   Imported: org.apache.maven.lifecycle < plexus.core
[DEBUG]   Imported: org.apache.maven.model < plexus.core
[DEBUG]   Imported: org.apache.maven.monitor < plexus.core
[DEBUG]   Imported: org.apache.maven.plugin < plexus.core
[DEBUG]   Imported: org.apache.maven.profiles < plexus.core
[DEBUG]   Imported: org.apache.maven.project < plexus.core
[DEBUG]   Imported: org.apache.maven.reporting < plexus.core
[DEBUG]   Imported: org.apache.maven.repository < plexus.core
[DEBUG]   Imported: org.apache.maven.rtinfo < plexus.core
[DEBUG]   Imported: org.apache.maven.settings < plexus.core
[DEBUG]   Imported: org.apache.maven.toolchain < plexus.core
[DEBUG]   Imported: org.apache.maven.usability < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.* < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.authentication < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.authorization < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.events < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.observers < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.proxy < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.repository < plexus.core
[DEBUG]   Imported: org.apache.maven.wagon.resource < plexus.core
[DEBUG]   Imported: org.codehaus.classworlds < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.* < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.classworlds < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.component < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.configuration < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.container < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.context < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.lifecycle < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.logging < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.personality < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.util.xml.Xpp3Dom < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.util.xml.pull.XmlPullParser < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.util.xml.pull.XmlPullParserException < plexus.core
[DEBUG]   Imported: org.codehaus.plexus.util.xml.pull.XmlSerializer < plexus.core
[DEBUG]   Imported: org.eclipse.aether.* < plexus.core
[DEBUG]   Imported: org.eclipse.aether.artifact < plexus.core
[DEBUG]   Imported: org.eclipse.aether.collection < plexus.core
[DEBUG]   Imported: org.eclipse.aether.deployment < plexus.core
[DEBUG]   Imported: org.eclipse.aether.graph < plexus.core
[DEBUG]   Imported: org.eclipse.aether.impl < plexus.core
[DEBUG]   Imported: org.eclipse.aether.installation < plexus.core
[DEBUG]   Imported: org.eclipse.aether.internal.impl < plexus.core
[DEBUG]   Imported: org.eclipse.aether.metadata < plexus.core
[DEBUG]   Imported: org.eclipse.aether.repository < plexus.core
[DEBUG]   Imported: org.eclipse.aether.resolution < plexus.core
[DEBUG]   Imported: org.eclipse.aether.spi < plexus.core
[DEBUG]   Imported: org.eclipse.aether.transfer < plexus.core
[DEBUG]   Imported: org.eclipse.aether.util < plexus.core
[DEBUG]   Imported: org.eclipse.aether.version < plexus.core
[DEBUG]   Imported: org.fusesource.jansi.* < plexus.core
[DEBUG]   Imported: org.slf4j.* < plexus.core
[DEBUG]   Imported: org.slf4j.event.* < plexus.core
[DEBUG]   Imported: org.slf4j.helpers.* < plexus.core
[DEBUG]   Imported: org.slf4j.spi.* < plexus.core
[DEBUG] Populating class realm maven.api
[DEBUG] Created adapter factory; available factories [file-lock, rwlock-local, semaphore-local, noop]; available name mappers [discriminating, file-gav, file-hgav, file-static, gav, static]
[INFO] Error stacktraces are turned on.
[DEBUG] Message scheme: color
[DEBUG] Message styles: debug info warning error success failure strong mojo project
[DEBUG] Reading global settings from C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\conf\settings.xml
[DEBUG] Reading user settings from C:\Users\HP\.m2\settings.xml
[DEBUG] Reading global toolchains from C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\conf\toolchains.xml
[DEBUG] Reading user toolchains from C:\Users\HP\.m2\toolchains.xml
[DEBUG] Using local repository at C:\Users\HP\.m2\repository
[DEBUG] Using manager EnhancedLocalRepositoryManager with priority 10.0 for C:\Users\HP\.m2\repository
[INFO] Scanning for projects...
[DEBUG] Creating adapter using nameMapper 'gav' and factory 'rwlock-local'
[DEBUG] Extension realms for project com.zirocraft:billingsoftware:jar:0.0.1-SNAPSHOT: (none)
[DEBUG] Looking up lifecycle mappings for packaging jar from ClassRealm[plexus.core, parent: null]
[DEBUG] Extension realms for project org.springframework.boot:spring-boot-starter-parent:pom:3.5.9: (none)
[DEBUG] Looking up lifecycle mappings for packaging pom from ClassRealm[plexus.core, parent: null]
[DEBUG] Extension realms for project org.springframework.boot:spring-boot-dependencies:pom:3.5.9: (none)
[DEBUG] Looking up lifecycle mappings for packaging pom from ClassRealm[plexus.core, parent: null]
[DEBUG] === REACTOR BUILD PLAN ================================================
[DEBUG] Project: com.zirocraft:billingsoftware:jar:0.0.1-SNAPSHOT
[DEBUG] Tasks:   [clean, test]
[DEBUG] Style:   Regular
[DEBUG] =======================================================================
[INFO]
[INFO] -------------------< com.zirocraft:billingsoftware >--------------------
[INFO] Building billingsoftware 0.0.1-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] Lifecycle clean -> [pre-clean, clean, post-clean]
[DEBUG] Lifecycle default -> [validate, initialize, generate-sources, process-sources, generate-resources, process-resources, compile, process-classes, generate-test-sources, process-test-sources, generate-test-resources, process-test-resources, test-compile, process-test-classes, test, prepare-package, package, pre-integration-test, integration-test, post-integration-test, verify, install, deploy]
[DEBUG] Lifecycle site -> [pre-site, site, post-site, site-deploy]
[DEBUG] === PROJECT BUILD PLAN ================================================
[DEBUG] Project:       com.zirocraft:billingsoftware:0.0.1-SNAPSHOT
[DEBUG] Dependencies (collect): []
[DEBUG] Dependencies (resolve): [compile, test]
[DEBUG] Repositories (dependencies): [central (https://repo.maven.apache.org/maven2, default, releases)]
[DEBUG] Repositories (plugins)     : [central (https://repo.maven.apache.org/maven2, default, releases)]
[DEBUG] -----------------------------------------------------------------------
[DEBUG] Goal:          org.apache.maven.plugins:maven-clean-plugin:3.4.1:clean (default-clean)
[DEBUG] Style:         Regular
[DEBUG] Configuration: <?xml version="1.0" encoding="UTF-8"?>
<configuration>
<directory default-value="${project.build.directory}"/>
<excludeDefaultDirectories default-value="false">${maven.clean.excludeDefaultDirectories}</excludeDefaultDirectories>
<failOnError default-value="true">${maven.clean.failOnError}</failOnError>
<fast default-value="false">${maven.clean.fast}</fast>
<fastDir>${maven.clean.fastDir}</fastDir>
<fastMode default-value="background">${maven.clean.fastMode}</fastMode>
<followSymLinks default-value="false">${maven.clean.followSymLinks}</followSymLinks>
<outputDirectory default-value="${project.build.outputDirectory}"/>
<reportDirectory default-value="${project.build.outputDirectory}"/>
<retryOnError default-value="true">${maven.clean.retryOnError}</retryOnError>
<session default-value="${session}"/>
<skip default-value="false">${maven.clean.skip}</skip>
<testOutputDirectory default-value="${project.build.testOutputDirectory}"/>
<verbose>${maven.clean.verbose}</verbose>
</configuration>
[DEBUG] -----------------------------------------------------------------------
[DEBUG] Goal:          org.apache.maven.plugins:maven-resources-plugin:3.3.1:resources (default-resources)
[DEBUG] Style:         Regular
[DEBUG] Configuration: <?xml version="1.0" encoding="UTF-8"?>
<configuration>
<addDefaultExcludes default-value="true"/>
<buildFilters default-value="${project.build.filters}"/>
<delimiters>
<delimiter>@</delimiter>
</delimiters>
<encoding default-value="${project.build.sourceEncoding}"/>
<escapeWindowsPaths default-value="true"/>
<fileNameFiltering default-value="false"/>
<includeEmptyDirs default-value="false"/>
<outputDirectory default-value="${project.build.outputDirectory}"/>
<overwrite default-value="false"/>
<project default-value="${project}"/>
<propertiesEncoding>UTF-8</propertiesEncoding>
<resources default-value="${project.resources}"/>
<session default-value="${session}"/>
<skip default-value="false">${maven.resources.skip}</skip>
<supportMultiLineFiltering default-value="false"/>
<useBuildFilters default-value="true"/>
<useDefaultDelimiters default-value="true">false</useDefaultDelimiters>
</configuration>
[DEBUG] -----------------------------------------------------------------------
[DEBUG] Goal:          org.apache.maven.plugins:maven-compiler-plugin:3.13.0:compile (default-compile)
[DEBUG] Style:         Regular
[DEBUG] Configuration: <?xml version="1.0" encoding="UTF-8"?>
<configuration>
<annotationProcessorPaths>
<path>
<groupId>org.projectlombok</groupId>
<artifactId>lombok</artifactId>
<version>1.18.36</version>
</path>
<path>
<groupId>org.springframework.boot</groupId>
<artifactId>spring-boot-configuration-processor</artifactId>
<version>3.5.9</version>
</path>
</annotationProcessorPaths>
<annotationProcessorPathsUseDepMgmt default-value="false"/>
<basedir default-value="${basedir}"/>
<buildDirectory default-value="${project.build.directory}"/>
<compilePath default-value="${project.compileClasspathElements}"/>
<compileSourceRoots default-value="${project.compileSourceRoots}"/>
<compilerId default-value="javac">${maven.compiler.compilerId}</compilerId>
<compilerReuseStrategy default-value="${reuseCreated}">${maven.compiler.compilerReuseStrategy}</compilerReuseStrategy>
<compilerVersion>${maven.compiler.compilerVersion}</compilerVersion>
<createMissingPackageInfoClass default-value="true">${maven.compiler.createMissingPackageInfoClass}</createMissingPackageInfoClass>
<debug default-value="true">${maven.compiler.debug}</debug>
<debugFileName default-value="javac"/>
<debuglevel>${maven.compiler.debuglevel}</debuglevel>
<enablePreview default-value="false">${maven.compiler.enablePreview}</enablePreview>
<encoding default-value="${project.build.sourceEncoding}">${encoding}</encoding>
<executable>${maven.compiler.executable}</executable>
<failOnError default-value="true">${maven.compiler.failOnError}</failOnError>
<failOnWarning default-value="false">${maven.compiler.failOnWarning}</failOnWarning>
<fileExtensions default-value="class,jar"/>
<forceJavacCompilerUse default-value="false">${maven.compiler.forceJavacCompilerUse}</forceJavacCompilerUse>
<forceLegacyJavacApi default-value="false">${maven.compiler.forceLegacyJavacApi}</forceLegacyJavacApi>
<fork default-value="false">${maven.compiler.fork}</fork>
<generatedSourcesDirectory default-value="${project.build.directory}/generated-sources/annotations"/>
<implicit>${maven.compiler.implicit}</implicit>
<maxmem>${maven.compiler.maxmem}</maxmem>
<meminitial>${maven.compiler.meminitial}</meminitial>
<mojoExecution default-value="${mojoExecution}"/>
<optimize default-value="false">${maven.compiler.optimize}</optimize>
<outputDirectory default-value="${project.build.outputDirectory}">${maven.compiler.outputDirectory}</outputDirectory>
<outputTimestamp default-value="${project.build.outputTimestamp}"/>
<parameters default-value="false">true</parameters>
<proc>${maven.compiler.proc}</proc>
<project default-value="${project}"/>
<projectArtifact default-value="${project.artifact}"/>
<release>${maven.compiler.release}</release>
<session default-value="${session}"/>
<showCompilationChanges default-value="false">${maven.compiler.showCompilationChanges}</showCompilationChanges>
<showDeprecation default-value="false">${maven.compiler.showDeprecation}</showDeprecation>
<showWarnings default-value="true">${maven.compiler.showWarnings}</showWarnings>
<skipMain>${maven.main.skip}</skipMain>
<skipMultiThreadWarning default-value="false">${maven.compiler.skipMultiThreadWarning}</skipMultiThreadWarning>
  <source default-value="1.8">${maven.compiler.source}</source>
  <staleMillis default-value="0">${lastModGranularityMs}</staleMillis>
  <target default-value="1.8">${maven.compiler.target}</target>
  <useIncrementalCompilation default-value="true">${maven.compiler.useIncrementalCompilation}</useIncrementalCompilation>
  <verbose default-value="false">${maven.compiler.verbose}</verbose>
</configuration>
[DEBUG] -----------------------------------------------------------------------
[DEBUG] Goal:          org.apache.maven.plugins:maven-resources-plugin:3.3.1:testResources (default-testResources)
[DEBUG] Style:         Regular
[DEBUG] Configuration: <?xml version="1.0" encoding="UTF-8"?>
<configuration>
  <addDefaultExcludes default-value="true"/>
  <buildFilters default-value="${project.build.filters}"/>
  <delimiters>
    <delimiter>@</delimiter>
  </delimiters>
  <encoding default-value="${project.build.sourceEncoding}"/>
  <escapeWindowsPaths default-value="true"/>
  <fileNameFiltering default-value="false"/>
  <includeEmptyDirs default-value="false"/>
  <outputDirectory default-value="${project.build.testOutputDirectory}"/>
  <overwrite default-value="false"/>
  <project default-value="${project}"/>
  <propertiesEncoding>UTF-8</propertiesEncoding>
  <resources default-value="${project.testResources}"/>
  <session default-value="${session}"/>
  <skip default-value="false">${maven.test.skip}</skip>
  <supportMultiLineFiltering default-value="false"/>
  <useBuildFilters default-value="true"/>
  <useDefaultDelimiters default-value="true">false</useDefaultDelimiters>
</configuration>
[DEBUG] -----------------------------------------------------------------------
[DEBUG] Goal:          org.apache.maven.plugins:maven-compiler-plugin:3.13.0:testCompile (default-testCompile)
[DEBUG] Style:         Regular
[DEBUG] Configuration: <?xml version="1.0" encoding="UTF-8"?>
<configuration>
  <annotationProcessorPaths>
    <path>
      <groupId>org.projectlombok</groupId>
      <artifactId>lombok</artifactId>
      <version>1.18.36</version>
    </path>
    <path>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-configuration-processor</artifactId>
      <version>3.5.9</version>
    </path>
  </annotationProcessorPaths>
  <annotationProcessorPathsUseDepMgmt default-value="false"/>
  <basedir default-value="${basedir}"/>
  <buildDirectory default-value="${project.build.directory}"/>
  <compileSourceRoots default-value="${project.testCompileSourceRoots}"/>
  <compilerId default-value="javac">${maven.compiler.compilerId}</compilerId>
  <compilerReuseStrategy default-value="${reuseCreated}">${maven.compiler.compilerReuseStrategy}</compilerReuseStrategy>
  <compilerVersion>${maven.compiler.compilerVersion}</compilerVersion>
  <createMissingPackageInfoClass default-value="true">${maven.compiler.createMissingPackageInfoClass}</createMissingPackageInfoClass>
  <debug default-value="true">${maven.compiler.debug}</debug>
  <debugFileName default-value="javac-test"/>
  <debuglevel>${maven.compiler.debuglevel}</debuglevel>
  <enablePreview default-value="false">${maven.compiler.enablePreview}</enablePreview>
  <encoding default-value="${project.build.sourceEncoding}">${encoding}</encoding>
  <executable>${maven.compiler.executable}</executable>
  <failOnError default-value="true">${maven.compiler.failOnError}</failOnError>
  <failOnWarning default-value="false">${maven.compiler.failOnWarning}</failOnWarning>
  <fileExtensions default-value="class,jar"/>
  <forceJavacCompilerUse default-value="false">${maven.compiler.forceJavacCompilerUse}</forceJavacCompilerUse>
  <forceLegacyJavacApi default-value="false">${maven.compiler.forceLegacyJavacApi}</forceLegacyJavacApi>
  <fork default-value="false">${maven.compiler.fork}</fork>
  <generatedTestSourcesDirectory default-value="${project.build.directory}/generated-test-sources/test-annotations"/>
  <implicit>${maven.compiler.implicit}</implicit>
  <maxmem>${maven.compiler.maxmem}</maxmem>
  <meminitial>${maven.compiler.meminitial}</meminitial>
  <mojoExecution default-value="${mojoExecution}"/>
  <optimize default-value="false">${maven.compiler.optimize}</optimize>
  <outputDirectory default-value="${project.build.testOutputDirectory}"/>
  <outputTimestamp default-value="${project.build.outputTimestamp}"/>
  <parameters default-value="false">true</parameters>
  <proc>${maven.compiler.proc}</proc>
  <project default-value="${project}"/>
  <release>${maven.compiler.release}</release>
  <session default-value="${session}"/>
  <showCompilationChanges default-value="false">${maven.compiler.showCompilationChanges}</showCompilationChanges>
  <showDeprecation default-value="false">${maven.compiler.showDeprecation}</showDeprecation>
  <showWarnings default-value="true">${maven.compiler.showWarnings}</showWarnings>
  <skip>${maven.test.skip}</skip>
  <skipMultiThreadWarning default-value="false">${maven.compiler.skipMultiThreadWarning}</skipMultiThreadWarning>
  <source default-value="1.8">${maven.compiler.source}</source>
  <staleMillis default-value="0">${lastModGranularityMs}</staleMillis>
  <target default-value="1.8">${maven.compiler.target}</target>
  <testPath default-value="${project.testClasspathElements}"/>
  <testRelease>${maven.compiler.testRelease}</testRelease>
  <testSource>${maven.compiler.testSource}</testSource>
  <testTarget>${maven.compiler.testTarget}</testTarget>
  <useIncrementalCompilation default-value="true">${maven.compiler.useIncrementalCompilation}</useIncrementalCompilation>
  <useModulePath default-value="true"/>
  <verbose default-value="false">${maven.compiler.verbose}</verbose>
</configuration>
[DEBUG] -----------------------------------------------------------------------
[DEBUG] Goal:          org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test (default-test)
[DEBUG] Style:         Regular
[DEBUG] Configuration: <?xml version="1.0" encoding="UTF-8"?>
<configuration>
  <additionalClasspathDependencies>${maven.test.additionalClasspathDependencies}</additionalClasspathDependencies>
  <additionalClasspathElements>${maven.test.additionalClasspath}</additionalClasspathElements>
  <argLine>${argLine}</argLine>
  <basedir default-value="${basedir}"/>
  <childDelegation default-value="false">${childDelegation}</childDelegation>
  <classesDirectory default-value="${project.build.outputDirectory}"/>
  <classpathDependencyExcludes>${maven.test.dependency.excludes}</classpathDependencyExcludes>
  <debugForkedProcess>${maven.surefire.debug}</debugForkedProcess>
  <dependenciesToScan>${dependenciesToScan}</dependenciesToScan>
  <disableXmlReport>${disableXmlReport}</disableXmlReport>
  <enableAssertions default-value="true">${enableAssertions}</enableAssertions>
  <enableOutErrElements default-value="true">${enableOutErrElements}</enableOutErrElements>
  <enableProcessChecker>${surefire.enableProcessChecker}</enableProcessChecker>
  <enablePropertiesElement default-value="true">${enablePropertiesElement}</enablePropertiesElement>
  <encoding default-value="${project.reporting.outputEncoding}">${surefire.encoding}</encoding>
  <excludeJUnit5Engines>${surefire.excludeJUnit5Engines}</excludeJUnit5Engines>
  <excludedEnvironmentVariables>${surefire.excludedEnvironmentVariables}</excludedEnvironmentVariables>
  <excludedGroups>${excludedGroups}</excludedGroups>
  <excludes>${surefire.excludes}</excludes>
  <excludesFile>${surefire.excludesFile}</excludesFile>
  <failIfNoSpecifiedTests default-value="true">${surefire.failIfNoSpecifiedTests}</failIfNoSpecifiedTests>
  <failIfNoTests default-value="false">${failIfNoTests}</failIfNoTests>
  <failOnFlakeCount default-value="0">${surefire.failOnFlakeCount}</failOnFlakeCount>
  <forkCount default-value="1">${forkCount}</forkCount>
  <forkNode>${surefire.forkNode}</forkNode>
  <forkedProcessExitTimeoutInSeconds default-value="30">${surefire.exitTimeout}</forkedProcessExitTimeoutInSeconds>
  <forkedProcessTimeoutInSeconds>${surefire.timeout}</forkedProcessTimeoutInSeconds>
  <groups>${groups}</groups>
  <includeJUnit5Engines>${surefire.includeJUnit5Engines}</includeJUnit5Engines>
  <includes>${surefire.includes}</includes>
  <includesFile>${surefire.includesFile}</includesFile>
  <junitArtifactName default-value="junit:junit">${junitArtifactName}</junitArtifactName>
  <jvm>${jvm}</jvm>
  <objectFactory>${objectFactory}</objectFactory>
  <parallel>${parallel}</parallel>
  <parallelMavenExecution default-value="${session.parallel}"/>
  <parallelOptimized default-value="true">${parallelOptimized}</parallelOptimized>
  <parallelTestsTimeoutForcedInSeconds>${surefire.parallel.forcedTimeout}</parallelTestsTimeoutForcedInSeconds>
  <parallelTestsTimeoutInSeconds>${surefire.parallel.timeout}</parallelTestsTimeoutInSeconds>
  <perCoreThreadCount default-value="true">${perCoreThreadCount}</perCoreThreadCount>
  <pluginArtifactMap>${plugin.artifactMap}</pluginArtifactMap>
  <pluginDescriptor default-value="${plugin}"/>
  <printSummary default-value="true">${surefire.printSummary}</printSummary>
  <project default-value="${project}"/>
  <projectArtifactMap>${project.artifactMap}</projectArtifactMap>
  <projectBuildDirectory default-value="${project.build.directory}"/>
  <promoteUserPropertiesToSystemProperties default-value="true"/>
  <redirectTestOutputToFile default-value="false">${maven.test.redirectTestOutputToFile}</redirectTestOutputToFile>
  <reportFormat default-value="brief">${surefire.reportFormat}</reportFormat>
  <reportNameSuffix default-value="">${surefire.reportNameSuffix}</reportNameSuffix>
  <reportsDirectory default-value="${project.build.directory}/surefire-reports"/>
  <rerunFailingTestsCount default-value="0">${surefire.rerunFailingTestsCount}</rerunFailingTestsCount>
  <reuseForks default-value="true">${reuseForks}</reuseForks>
  <runOrder default-value="filesystem">${surefire.runOrder}</runOrder>
  <runOrderRandomSeed>${surefire.runOrder.random.seed}</runOrderRandomSeed>
  <session default-value="${session}"/>
  <shutdown default-value="exit">${surefire.shutdown}</shutdown>
  <skip default-value="false">${maven.test.skip}</skip>
  <skipAfterFailureCount default-value="0">${surefire.skipAfterFailureCount}</skipAfterFailureCount>
  <skipExec>${maven.test.skip.exec}</skipExec>
  <skipTests default-value="false">${skipTests}</skipTests>
  <suiteXmlFiles>${surefire.suiteXmlFiles}</suiteXmlFiles>
  <systemPropertiesFile>${surefire.systemPropertiesFile}</systemPropertiesFile>
  <tempDir default-value="surefire">${tempDir}</tempDir>
  <test>${test}</test>
  <testClassesDirectory default-value="${project.build.testOutputDirectory}"/>
  <testFailureIgnore default-value="false">${maven.test.failure.ignore}</testFailureIgnore>
  <testNGArtifactName default-value="org.testng:testng">${testNGArtifactName}</testNGArtifactName>
  <testSourceDirectory default-value="${project.build.testSourceDirectory}"/>
  <threadCount>${threadCount}</threadCount>
  <threadCountClasses default-value="0">${threadCountClasses}</threadCountClasses>
  <threadCountMethods default-value="0">${threadCountMethods}</threadCountMethods>
  <threadCountSuites default-value="0">${threadCountSuites}</threadCountSuites>
  <trimStackTrace default-value="false">${trimStackTrace}</trimStackTrace>
  <useFile default-value="true">${surefire.useFile}</useFile>
  <useManifestOnlyJar default-value="true">${surefire.useManifestOnlyJar}</useManifestOnlyJar>
  <useModulePath default-value="true">${surefire.useModulePath}</useModulePath>
  <useSystemClassLoader default-value="true">${surefire.useSystemClassLoader}</useSystemClassLoader>
  <useUnlimitedThreads default-value="false">${useUnlimitedThreads}</useUnlimitedThreads>
  <workingDirectory>${basedir}</workingDirectory>
</configuration>
[DEBUG] =======================================================================
[DEBUG] Using mirror maven-default-http-blocker (http://0.0.0.0/) for vaadin-snapshots (http://oss.sonatype.org/content/repositories/vaadin-snapshots/).
[DEBUG] Using mirror maven-default-http-blocker (http://0.0.0.0/) for vaadin-releases (http://oss.sonatype.org/content/repositories/vaadin-releases/).
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=1409900, ConflictMarker.markTime=450100, ConflictMarker.nodeCount=314, ConflictIdSorter.graphTime=2245800, ConflictIdSorter.topsortTime=1479500, ConflictIdSorter.conflictIdCount=140, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=13044199, ConflictResolver.conflictItemCount=278, DfDependencyCollector.collectTime=1026207201, DfDependencyCollector.transformTime=22096300}
[DEBUG] com.zirocraft:billingsoftware:jar:0.0.1-SNAPSHOT
[DEBUG]    org.springframework.boot:spring-boot-starter-web:jar:3.5.9:compile
[DEBUG]       org.springframework.boot:spring-boot-starter:jar:3.5.9:compile (version managed from 3.5.9)
[DEBUG]          org.springframework.boot:spring-boot-starter-logging:jar:3.5.9:compile (version managed from 3.5.9)
[DEBUG]             ch.qos.logback:logback-classic:jar:1.5.22:compile (version managed from 1.5.22)
[DEBUG]                ch.qos.logback:logback-core:jar:1.5.22:compile (version managed from 1.5.22)
[DEBUG]             org.apache.logging.log4j:log4j-to-slf4j:jar:2.24.3:compile (version managed from 2.24.3)
[DEBUG]                org.apache.logging.log4j:log4j-api:jar:2.24.3:compile (version managed from 2.24.3)
[DEBUG]             org.slf4j:jul-to-slf4j:jar:2.0.17:compile (version managed from 2.0.17)
[DEBUG]          jakarta.annotation:jakarta.annotation-api:jar:2.1.1:compile (version managed from 2.1.1)
[DEBUG]          org.yaml:snakeyaml:jar:2.4:compile (version managed from 2.4)
[DEBUG]       org.springframework.boot:spring-boot-starter-json:jar:3.5.9:compile (version managed from 3.5.9)
[DEBUG]          com.fasterxml.jackson.datatype:jackson-datatype-jdk8:jar:2.19.4:compile (version managed from 2.19.4)
[DEBUG]          com.fasterxml.jackson.datatype:jackson-datatype-jsr310:jar:2.19.4:compile (version managed from 2.19.4)
[DEBUG]          com.fasterxml.jackson.module:jackson-module-parameter-names:jar:2.19.4:compile (version managed from 2.19.4)
[DEBUG]       org.springframework.boot:spring-boot-starter-tomcat:jar:3.5.9:compile (version managed from 3.5.9)
[DEBUG]          org.apache.tomcat.embed:tomcat-embed-core:jar:10.1.50:compile (version managed from 10.1.50)
[DEBUG]          org.apache.tomcat.embed:tomcat-embed-websocket:jar:10.1.50:compile (version managed from 10.1.50)
[DEBUG]       org.springframework:spring-web:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]          org.springframework:spring-beans:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]          io.micrometer:micrometer-observation:jar:1.15.7:compile (version managed from 1.14.14)
[DEBUG]             io.micrometer:micrometer-commons:jar:1.15.7:compile (version managed from 1.15.7)
[DEBUG]       org.springframework:spring-webmvc:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]          org.springframework:spring-context:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]          org.springframework:spring-expression:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]    com.googlecode.owasp-java-html-sanitizer:owasp-java-html-sanitizer:jar:20220608.1:compile
[DEBUG]       com.google.guava:guava:jar:30.1-jre:compile
[DEBUG]          com.google.guava:failureaccess:jar:1.0.1:compile
[DEBUG]          com.google.guava:listenablefuture:jar:9999.0-empty-to-avoid-conflict-with-guava:compile
[DEBUG]          com.google.code.findbugs:jsr305:jar:3.0.2:compile
[DEBUG]          com.google.j2objc:j2objc-annotations:jar:1.3:compile
[DEBUG]    org.springframework.boot:spring-boot-devtools:jar:3.5.9:runtime (optional)
[DEBUG]       org.springframework.boot:spring-boot:jar:3.5.9:compile (version managed from 3.5.9)
[DEBUG]       org.springframework.boot:spring-boot-autoconfigure:jar:3.5.9:compile (version managed from 3.5.9)
[DEBUG]    org.projectlombok:lombok:jar:1.18.36:compile
[DEBUG]    org.springframework.boot:spring-boot-starter-test:jar:3.5.9:test
[DEBUG]       org.springframework.boot:spring-boot-test:jar:3.5.9:test (version managed from 3.5.9)
[DEBUG]       org.springframework.boot:spring-boot-test-autoconfigure:jar:3.5.9:test (version managed from 3.5.9)
[DEBUG]       com.jayway.jsonpath:json-path:jar:2.9.0:test (version managed from 2.9.0)
[DEBUG]       jakarta.xml.bind:jakarta.xml.bind-api:jar:4.0.4:compile (version managed from 4.0.4)
[DEBUG]          jakarta.activation:jakarta.activation-api:jar:2.1.4:compile (version managed from 2.1.4)
[DEBUG]       net.minidev:json-smart:jar:2.5.2:test (version managed from 2.5.2)
[DEBUG]          net.minidev:accessors-smart:jar:2.5.2:test
[DEBUG]             org.ow2.asm:asm:jar:9.7.1:test
[DEBUG]       org.assertj:assertj-core:jar:3.27.6:test (version managed from 3.27.6)
[DEBUG]          net.bytebuddy:byte-buddy:jar:1.17.8:runtime (version managed from 1.17.7)
[DEBUG]       org.awaitility:awaitility:jar:4.2.2:test (version managed from 4.2.2)
[DEBUG]       org.hamcrest:hamcrest:jar:3.0:test (version managed from 3.0)
[DEBUG]       org.junit.jupiter:junit-jupiter:jar:5.12.2:test (version managed from 5.12.2)
[DEBUG]          org.junit.jupiter:junit-jupiter-api:jar:5.12.2:test (version managed from 5.12.2)
[DEBUG]             org.opentest4j:opentest4j:jar:1.3.0:test
[DEBUG]             org.junit.platform:junit-platform-commons:jar:1.12.2:test (version managed from 1.12.2)
[DEBUG]             org.apiguardian:apiguardian-api:jar:1.1.2:test
[DEBUG]          org.junit.jupiter:junit-jupiter-params:jar:5.12.2:test (version managed from 5.12.2)
[DEBUG]          org.junit.jupiter:junit-jupiter-engine:jar:5.12.2:test (version managed from 5.12.2)
[DEBUG]             org.junit.platform:junit-platform-engine:jar:1.12.2:test (version managed from 1.12.2)
[DEBUG]       org.mockito:mockito-core:jar:5.17.0:test (version managed from 5.17.0)
[DEBUG]          net.bytebuddy:byte-buddy-agent:jar:1.17.8:test (version managed from 1.15.11)
[DEBUG]          org.objenesis:objenesis:jar:3.3:test
[DEBUG]       org.mockito:mockito-junit-jupiter:jar:5.17.0:test (version managed from 5.17.0)
[DEBUG]       org.skyscreamer:jsonassert:jar:1.5.3:test (version managed from 1.5.3)
[DEBUG]          com.vaadin.external.google:android-json:jar:0.0.20131108.vaadin1:test
[DEBUG]       org.springframework:spring-core:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]          org.springframework:spring-jcl:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]       org.springframework:spring-test:jar:6.2.15:test (version managed from 6.2.15)
[DEBUG]       org.xmlunit:xmlunit-core:jar:2.10.4:test (version managed from 2.10.4)
[DEBUG]    org.springframework.boot:spring-boot-starter-data-jpa:jar:3.5.9:compile
[DEBUG]       org.springframework.boot:spring-boot-starter-jdbc:jar:3.5.9:compile (version managed from 3.5.9)
[DEBUG]          com.zaxxer:HikariCP:jar:6.3.3:compile (version managed from 6.3.3)
[DEBUG]          org.springframework:spring-jdbc:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]       org.hibernate.orm:hibernate-core:jar:6.6.39.Final:compile (version managed from 6.6.39.Final)
[DEBUG]          jakarta.persistence:jakarta.persistence-api:jar:3.1.0:compile (version managed from 3.1.0)
[DEBUG]          jakarta.transaction:jakarta.transaction-api:jar:2.0.1:compile (version managed from 2.0.1)
[DEBUG]          org.jboss.logging:jboss-logging:jar:3.6.1.Final:compile (version managed from 3.5.0.Final)
[DEBUG]          org.hibernate.common:hibernate-commons-annotations:jar:7.0.3.Final:runtime
[DEBUG]          io.smallrye:jandex:jar:3.2.0:runtime
[DEBUG]          com.fasterxml:classmate:jar:1.7.1:compile (version managed from 1.5.1)
[DEBUG]          org.glassfish.jaxb:jaxb-runtime:jar:4.0.6:runtime (version managed from 4.0.2)
[DEBUG]             org.glassfish.jaxb:jaxb-core:jar:4.0.6:runtime (version managed from 4.0.6)
[DEBUG]                org.eclipse.angus:angus-activation:jar:2.0.3:runtime (version managed from 2.0.3)
[DEBUG]                org.glassfish.jaxb:txw2:jar:4.0.6:runtime (version managed from 4.0.6)
[DEBUG]                com.sun.istack:istack-commons-runtime:jar:4.1.2:runtime (version managed from 4.1.2)
[DEBUG]          jakarta.inject:jakarta.inject-api:jar:2.0.1:runtime (version managed from 2.0.1)
[DEBUG]          org.antlr:antlr4-runtime:jar:4.13.0:compile
[DEBUG]       org.springframework.data:spring-data-jpa:jar:3.5.7:compile (version managed from 3.5.7)
[DEBUG]          org.springframework.data:spring-data-commons:jar:3.5.7:compile (version managed from 3.5.7)
[DEBUG]          org.springframework:spring-orm:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]          org.springframework:spring-tx:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]       org.springframework:spring-aspects:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]          org.aspectj:aspectjweaver:jar:1.9.25.1:compile (version managed from 1.9.22.1)
[DEBUG]    com.mysql:mysql-connector-j:jar:9.5.0:runtime (exclusions managed from [com.google.protobuf:protobuf-java:*:*])
[DEBUG]    org.springframework.boot:spring-boot-starter-security:jar:3.5.9:compile
[DEBUG]       org.springframework:spring-aop:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]       org.springframework.security:spring-security-config:jar:6.5.7:compile (version managed from 6.5.7)
[DEBUG]          org.springframework.security:spring-security-core:jar:6.5.7:compile (version managed from 6.5.7)
[DEBUG]             org.springframework.security:spring-security-crypto:jar:6.5.7:compile (version managed from 6.5.7)
[DEBUG]       org.springframework.security:spring-security-web:jar:6.5.7:compile (version managed from 6.5.7)
[DEBUG]    io.jsonwebtoken:jjwt:jar:0.9.1:compile
[DEBUG]       com.fasterxml.jackson.core:jackson-databind:jar:2.19.4:compile (version managed from 2.9.6)
[DEBUG]          com.fasterxml.jackson.core:jackson-annotations:jar:2.19.4:compile (version managed from 2.19.4)
[DEBUG]          com.fasterxml.jackson.core:jackson-core:jar:2.19.4:compile (version managed from 2.19.4)
[DEBUG]    javax.xml.bind:jaxb-api:jar:2.3.1:compile
[DEBUG]       javax.activation:javax.activation-api:jar:1.2.0:compile
[DEBUG]    io.github.cdimascio:dotenv-java:jar:3.0.0:compile
[DEBUG]    org.apache.tika:tika-core:jar:2.9.2:compile
[DEBUG]       org.slf4j:slf4j-api:jar:2.0.17:compile (version managed from 2.0.10)
[DEBUG]    com.bucket4j:bucket4j-core:jar:8.10.1:compile
[DEBUG]    org.springframework.boot:spring-boot-starter-validation:jar:3.5.9:compile
[DEBUG]       org.apache.tomcat.embed:tomcat-embed-el:jar:10.1.50:compile (version managed from 10.1.50)
[DEBUG]       org.hibernate.validator:hibernate-validator:jar:8.0.3.Final:compile (version managed from 8.0.3.Final)
[DEBUG]          jakarta.validation:jakarta.validation-api:jar:3.0.2:compile (version managed from 3.0.2)
[DEBUG]    com.github.ben-manes.caffeine:caffeine:jar:3.1.8:compile
[DEBUG]       org.checkerframework:checker-qual:jar:3.37.0:compile
[DEBUG]       com.google.errorprone:error_prone_annotations:jar:2.21.1:compile
[DEBUG]    org.springframework.boot:spring-boot-starter-websocket:jar:3.5.9:compile
[DEBUG]       org.springframework:spring-messaging:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]       org.springframework:spring-websocket:jar:6.2.15:compile (version managed from 6.2.15)
[DEBUG]    org.springdoc:springdoc-openapi-starter-webmvc-ui:jar:2.2.0:compile
[DEBUG]       org.webjars:swagger-ui:jar:5.2.0:compile
[DEBUG]    org.springdoc:springdoc-openapi-starter-webmvc-api:jar:2.2.0:compile
[DEBUG]       org.springdoc:springdoc-openapi-starter-common:jar:2.2.0:compile
[DEBUG]          io.swagger.core.v3:swagger-core-jakarta:jar:2.2.15:compile
[DEBUG]             org.apache.commons:commons-lang3:jar:3.17.0:compile (version managed from 3.12.0)
[DEBUG]             io.swagger.core.v3:swagger-annotations-jakarta:jar:2.2.15:compile
[DEBUG]             io.swagger.core.v3:swagger-models-jakarta:jar:2.2.15:compile
[DEBUG]             com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:jar:2.19.4:compile (version managed from 2.15.1)
[DEBUG]    org.springframework.boot:spring-boot-testcontainers:jar:3.5.9:test
[DEBUG]       org.testcontainers:testcontainers:jar:2.0.5:test (version managed from 1.21.4)
[DEBUG]          org.apache.commons:commons-compress:jar:1.28.0:test
[DEBUG]             commons-codec:commons-codec:jar:1.18.0:test (version managed from 1.19.0)
[DEBUG]          org.rnorth.duct-tape:duct-tape:jar:1.0.8:test
[DEBUG]             org.jetbrains:annotations:jar:17.0.0:test
[DEBUG]          com.github.docker-java:docker-java-api:jar:3.7.1:test
[DEBUG]          com.github.docker-java:docker-java-transport-zerodep:jar:3.7.1:test
[DEBUG]             com.github.docker-java:docker-java-transport:jar:3.7.1:test
[DEBUG]             net.java.dev.jna:jna:jar:5.18.1:test
[DEBUG]    org.testcontainers:testcontainers-junit-jupiter:jar:2.0.5:test
[DEBUG]    org.testcontainers:testcontainers-mysql:jar:2.0.5:test
[DEBUG]       org.testcontainers:testcontainers-jdbc:jar:2.0.5:test (version managed from 2.0.5)
[DEBUG]          org.testcontainers:testcontainers-database-commons:jar:2.0.5:test (version managed from 2.0.5)
[DEBUG]    commons-io:commons-io:jar:2.20.0:compile
[INFO] 
[INFO] --- clean:3.4.1:clean (default-clean) @ billingsoftware ---
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=95500, ConflictMarker.markTime=41899, ConflictMarker.nodeCount=2, ConflictIdSorter.graphTime=53801, ConflictIdSorter.topsortTime=9800, ConflictIdSorter.conflictIdCount=2, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=153800, ConflictResolver.conflictItemCount=2, DfDependencyCollector.collectTime=8897499, DfDependencyCollector.transformTime=367501}
[DEBUG] org.apache.maven.plugins:maven-clean-plugin:jar:3.4.1
[DEBUG]    org.codehaus.plexus:plexus-utils:jar:4.0.1:compile
[DEBUG] Created new class realm plugin>org.apache.maven.plugins:maven-clean-plugin:3.4.1
[DEBUG] Importing foreign packages into class realm plugin>org.apache.maven.plugins:maven-clean-plugin:3.4.1
[DEBUG]   Imported:  < maven.api
[DEBUG] Populating class realm plugin>org.apache.maven.plugins:maven-clean-plugin:3.4.1
[DEBUG]   Included: org.apache.maven.plugins:maven-clean-plugin:jar:3.4.1
[DEBUG]   Included: org.codehaus.plexus:plexus-utils:jar:4.0.1
[DEBUG] Loading mojo org.apache.maven.plugins:maven-clean-plugin:3.4.1:clean from plugin realm ClassRealm[plugin>org.apache.maven.plugins:maven-clean-plugin:3.4.1, parent: jdk.internal.loader.ClassLoaders$AppClassLoader@33909752]
[DEBUG] Configuring mojo execution 'org.apache.maven.plugins:maven-clean-plugin:3.4.1:clean:default-clean' with basic configurator -->
[DEBUG]   (f) directory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target
[DEBUG]   (f) excludeDefaultDirectories = false
[DEBUG]   (f) failOnError = true
[DEBUG]   (f) fast = false
[DEBUG]   (f) fastMode = background
[DEBUG]   (f) followSymLinks = false
[DEBUG]   (f) outputDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG]   (f) reportDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG]   (f) retryOnError = true
[DEBUG]   (f) session = org.apache.maven.execution.MavenSession@3791f50e
[DEBUG]   (f) skip = false
[DEBUG]   (f) testOutputDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes
[DEBUG] -- end configuration --
[INFO] Deleting C:\Users\HP\Documents\SpringBootPOSV2\backend\target
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\application.properties
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\banner.txt
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\BillingsoftwareApplication.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config\OpenAPIConfig.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config\RateLimitConfig.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config\SecurityConfig.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config\StoreContext.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config\TenantConfig.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config\WebConfig.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config\WebSocketConfig.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\config
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\AuditController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\AuthController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\CategoryController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\IngredientController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\ItemController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\OrderController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\RecipeController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\SettingController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\ShiftController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\UserController.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller\UtilController.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\controller
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\engine\InventoryEngine.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\engine\PricingEngine.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\engine
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\AuditLogEntity$AuditLogEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\AuditLogEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\BaseTenantEntity$BaseTenantEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\BaseTenantEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\CategoryEntity$CategoryEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\CategoryEntity$CategoryEntityBuilderImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\CategoryEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\AuditSeverity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\FulfillmentStatus.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\KitchenStatus.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\OrderStatus.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\PaymentMethod.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\PaymentStatus.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\ShiftStatus.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\TransactionType.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums\UserStatus.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\enums
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\ExpenseEntity$ExpenseEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\ExpenseEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\ItemEntity$ItemEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\ItemEntity$ItemEntityBuilderImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\ItemEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\OrderEntity$OrderEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\OrderEntity$OrderEntityBuilderImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\OrderEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\OrderItemEntity$OrderItemEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\OrderItemEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\RecipeEntity$RecipeEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\RecipeEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\SettingEntity$SettingEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\SettingEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\ShiftEntity$ShiftEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\ShiftEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\StockLedgerEntity$StockLedgerEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\StockLedgerEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\StoreEntity$StoreEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\StoreEntity$StoreEntityBuilderImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\StoreEntity.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\UserEntity$UserEntityBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\UserEntity$UserEntityBuilderImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity\UserEntity.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\entity
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\event\OrderEvent.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\event\OrderEventListener.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\event
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\exception\GlobalExceptionHandler.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\exception\InvalidStoreAccessException.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\exception\MissingStoreContextException.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\exception
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\filter\JwtRequestFilter.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\filter\RateLimitFilter.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\filter\TenantFilter.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\filter
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\ApiErrorResponse.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\ApiResponse$ApiResponseBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\ApiResponse.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\AuthRequest.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\AuthResponse$AuthResponseBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\AuthResponse$UserInfo$UserInfoBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\AuthResponse$UserInfo.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\AuthResponse.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\CategoryRequest$CategoryRequestBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\CategoryRequest.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\CategoryResponse$CategoryResponseBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\CategoryResponse.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\DashboardSummaryDTO$DashboardSummaryDTOBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\DashboardSummaryDTO.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\ItemRequest$ItemRequestBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\ItemRequest.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\ItemResponse$ItemResponseBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\ItemResponse.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\OrderRequest$CartItem.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\OrderRequest.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\PaginatedResponse$PaginatedResponseBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\PaginatedResponse.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\TopProductDTO.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\UserRequest$UserRequestBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\UserRequest.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\UserResponse$UserResponseBuilder.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io\UserResponse.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\io
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\AuditLogRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\CategoryRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\ExpenseRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\ItemRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\OrderRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\RecipeRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\SettingRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\ShiftRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\StockLedgerRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\StoreRepository.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository\UserRepository.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\repository
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\CategoryService.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\FileUploadService.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\AppUserDetailService.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\AuditServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\AuthServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\CategoryServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\FileUploadServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\ItemServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\OrderServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\RecipeServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\SettingServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\ShiftServiceImpl.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl\UserServiceImpl.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\impl
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\ItemService.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service\UserService.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\service
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\util\JwtUtil.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\util\SanitizerUtil.class
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\util\ShiftCleanupTask.class
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\util
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\d4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\d58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources\annotations
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\maven-status\maven-compiler-plugin\compile\default-compile\createdFiles.lst
[INFO] Deleting file C:\Users\HP\Documents\SpringBootPOSV2\backend\target\maven-status\maven-compiler-plugin\compile\default-compile\inputFiles.lst
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\maven-status\maven-compiler-plugin\compile\default-compile
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\maven-status\maven-compiler-plugin\compile
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\maven-status\maven-compiler-plugin
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\maven-status
[INFO] Deleting directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target
[DEBUG] Skipping non-existing directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG] Skipping non-existing directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes
[DEBUG] Skipping non-existing directory C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[INFO] 
[INFO] --- resources:3.3.1:resources (default-resources) @ billingsoftware ---
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=29199, ConflictMarker.markTime=50101, ConflictMarker.nodeCount=13, ConflictIdSorter.graphTime=45701, ConflictIdSorter.topsortTime=15799, ConflictIdSorter.conflictIdCount=9, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=336101, ConflictResolver.conflictItemCount=13, DfDependencyCollector.collectTime=64842799, DfDependencyCollector.transformTime=498501}
[DEBUG] org.apache.maven.plugins:maven-resources-plugin:jar:3.3.1
[DEBUG]    org.codehaus.plexus:plexus-interpolation:jar:1.26:runtime
[DEBUG]    org.codehaus.plexus:plexus-utils:jar:3.5.1:compile
[DEBUG]    org.apache.maven.shared:maven-filtering:jar:3.3.1:compile
[DEBUG]       javax.inject:javax.inject:jar:1:compile
[DEBUG]       org.slf4j:slf4j-api:jar:1.7.36:compile
[DEBUG]       org.sonatype.plexus:plexus-build-api:jar:0.0.7:compile
[DEBUG]    commons-io:commons-io:jar:2.11.0:compile
[DEBUG]    org.apache.commons:commons-lang3:jar:3.12.0:compile
[DEBUG] Created new class realm plugin>org.apache.maven.plugins:maven-resources-plugin:3.3.1
[DEBUG] Importing foreign packages into class realm plugin>org.apache.maven.plugins:maven-resources-plugin:3.3.1
[DEBUG]   Imported:  < maven.api
[DEBUG] Populating class realm plugin>org.apache.maven.plugins:maven-resources-plugin:3.3.1
[DEBUG]   Included: org.apache.maven.plugins:maven-resources-plugin:jar:3.3.1
[DEBUG]   Included: org.codehaus.plexus:plexus-interpolation:jar:1.26
[DEBUG]   Included: org.codehaus.plexus:plexus-utils:jar:3.5.1
[DEBUG]   Included: org.apache.maven.shared:maven-filtering:jar:3.3.1
[DEBUG]   Included: org.sonatype.plexus:plexus-build-api:jar:0.0.7
[DEBUG]   Included: commons-io:commons-io:jar:2.11.0
[DEBUG]   Included: org.apache.commons:commons-lang3:jar:3.12.0
[DEBUG] Loading mojo org.apache.maven.plugins:maven-resources-plugin:3.3.1:resources from plugin realm ClassRealm[plugin>org.apache.maven.plugins:maven-resources-plugin:3.3.1, parent: jdk.internal.loader.ClassLoaders$AppClassLoader@33909752]
[DEBUG] Configuring mojo execution 'org.apache.maven.plugins:maven-resources-plugin:3.3.1:resources:default-resources' with basic configurator -->
[DEBUG]   (f) addDefaultExcludes = true
[DEBUG]   (f) buildFilters = []
[DEBUG]   (s) delimiters = [@]
[DEBUG]   (f) encoding = UTF-8
[DEBUG]   (f) escapeWindowsPaths = true
[DEBUG]   (f) fileNameFiltering = false
[DEBUG]   (s) includeEmptyDirs = false
[DEBUG]   (s) outputDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG]   (s) overwrite = false
[DEBUG]   (f) project = MavenProject: com.zirocraft:billingsoftware:0.0.1-SNAPSHOT @ C:\Users\HP\Documents\SpringBootPOSV2\backend\pom.xml
[DEBUG]   (f) propertiesEncoding = UTF-8
[DEBUG]   (s) resources = [Resource {targetPath: null, filtering: true, FileSet {directory: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources, PatternSet [includes: {**/application*.yml, **/application*.yaml, **/application*.properties}, excludes: {}]}}, Resource {targetPath: null, filtering: false, FileSet {directory: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources, PatternSet [includes: {}, excludes: {**/application*.yml, **/application*.yaml, **/application*.properties}]}}]
[DEBUG]   (f) session = org.apache.maven.execution.MavenSession@3791f50e
[DEBUG]   (f) skip = false
[DEBUG]   (f) supportMultiLineFiltering = false
[DEBUG]   (f) useBuildFilters = true
[DEBUG]   (s) useDefaultDelimiters = false
[DEBUG] -- end configuration --
[DEBUG] properties used:
[DEBUG] activemq.version: 6.1.8
[DEBUG] angus-mail.version: 2.0.5
[DEBUG] artemis.version: 2.40.0
[DEBUG] aspectj.version: 1.9.25.1
[DEBUG] assertj.version: 3.27.6
[DEBUG] awaitility.version: 4.2.2
[DEBUG] brave.version: 6.1.0
[DEBUG] build-helper-maven-plugin.version: 3.6.1
[DEBUG] byte-buddy.version: 1.17.8
[DEBUG] cache2k.version: 2.6.1.Final
[DEBUG] caffeine.version: 3.2.3
[DEBUG] cassandra-driver.version: 4.19.2
[DEBUG] classmate.version: 1.7.1
[DEBUG] classworlds.conf: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\bin\m2.conf
[DEBUG] commons-codec.version: 1.18.0
[DEBUG] commons-dbcp2.version: 2.13.0
[DEBUG] commons-lang3.version: 3.17.0
[DEBUG] commons-pool.version: 1.6
[DEBUG] commons-pool2.version: 2.12.1
[DEBUG] couchbase-client.version: 3.8.3
[DEBUG] crac.version: 1.5.0
[DEBUG] cyclonedx-maven-plugin.version: 2.9.1
[DEBUG] db2-jdbc.version: 12.1.3.0
[DEBUG] dependency-management-plugin.version: 1.1.7
[DEBUG] derby.version: 10.16.1.1
[DEBUG] ehcache3.version: 3.10.9
[DEBUG] elasticsearch-client.version: 8.18.8
[DEBUG] env.=::: ::\
[DEBUG] env.=C:: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.ALLUSERSPROFILE: C:\ProgramData
[DEBUG] env.APPDATA: C:\Users\HP\AppData\Roaming
[DEBUG] env.CHOCOLATEYINSTALL: C:\ProgramData\chocolatey
[DEBUG] env.CHOCOLATEYLASTPATHUPDATE: 133847974001661469
[DEBUG] env.CLASSWORLDS_JAR: "C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\boot\plexus-classworlds-2.7.0.jar"
[DEBUG] env.CLASSWORLDS_LAUNCHER: org.codehaus.plexus.classworlds.launcher.Launcher
[DEBUG] env.COMMONPROGRAMFILES: C:\Program Files\Common Files
[DEBUG] env.COMMONPROGRAMFILES(X86): C:\Program Files (x86)\Common Files
[DEBUG] env.COMMONPROGRAMW6432: C:\Program Files\Common Files
[DEBUG] env.COMPUTERNAME: DESKTOP-G2NNKQU
[DEBUG] env.COMSPEC: C:\WINDOWS\system32\cmd.exe
[DEBUG] env.C_EM64T_REDIST11: C:\Program Files (x86)\Common Files\Intel\Shared Files\cpp\
[DEBUG] env.DRIVERDATA: C:\Windows\System32\Drivers\DriverData
[DEBUG] env.EFC_10600_1262719628: 1
[DEBUG] env.EFC_10600_1592913036: 1
[DEBUG] env.EFC_10600_2283032206: 1
[DEBUG] env.EFC_10600_2775293581: 1
[DEBUG] env.EFC_10600_3789132940: 1
[DEBUG] env.ERROR_CODE: 0
[DEBUG] env.EXEC_DIR: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.FIG_TERM: 1
[DEBUG] env.FPS_BROWSER_APP_PROFILE_STRING: Internet Explorer
[DEBUG] env.FPS_BROWSER_USER_PROFILE_STRING: Default
[DEBUG] env.HOMEDRIVE: C:
[DEBUG] env.HOMEPATH: \Users\HP
[DEBUG] env.IGCCSVC_DB: AQAAANCMnd8BFdERjHoAwE/Cl+sBAAAADHSpa4XoeU+E5O6xknOUwQQAAAACAAAAAAAQZgAAAAEAACAAAAANl0ZsAysbz+LCYT1YvCvN8kmfFeqrE6bHLGkTPJgDiAAAAAAOgAAAAAIAACAAAACOYDTPe+O4kBFBtNhX5Idtf1/FhW2HxmiZBIEulVlpyGAAAADOdwMw5FMTNWD9K2uDnuQ1L3DwtD7Bfm+ThcBwq9j1FLb8IbIeDEUkDdryO+HvVr90166ZmA0stQ+77uFWOb1PLuIk8+jUIbC1rAdmknkTLdggrOEw5MLJ1CV3/UQA2vBAAAAATE0peG3EfmPFQ41a0TngA9igAsOf9sKTTMGjnzzeZPe2L564jdk0omw4N2FbEFbUiPfqB//I5zw49AeiQ0MBiQ==
[DEBUG] env.INTELLIJ IDEA: C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\bin
[DEBUG] env.INTELLIJ_TERMINAL_COMMAND_BLOCKS_REWORKED: 1
[DEBUG] env.JAVACMD: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin\java.exe
[DEBUG] env.JVMCONFIG: \.mvn\jvm.config
[DEBUG] env.LOCALAPPDATA: C:\Users\HP\AppData\Local
[DEBUG] env.LOGONSERVER: \\DESKTOP-G2NNKQU
[DEBUG] env.MAVEN_CMD_LINE_ARGS: clean test -X
[DEBUG] env.MAVEN_HOME: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476
[DEBUG] env.MAVEN_PROJECTBASEDIR: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.NUMBER_OF_PROCESSORS: 16
[DEBUG] env.ONEDRIVE: C:\Users\HP\OneDrive
[DEBUG] env.ONEDRIVECONSUMER: C:\Users\HP\OneDrive
[DEBUG] env.OS: Windows_NT
[DEBUG] env.PATH: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin;C:\Program Files (x86)\Common Files\Intel\Shared Files\cpp\bin\Intel64;C:\WINDOWS\system32;C:\WINDOWS;C:\WINDOWS\System32\Wbem;C:\WINDOWS\System32\WindowsPowerShell\v1.0\;C:\WINDOWS\System32\OpenSSH\;C:\xampp\php;C:\Program Files\Git\cmd;C:\ProgramData\chocolatey\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Program Files\nodejs\;C:\ffmpeg\bin;C:\Users\HP\AppData\Local\Programs\Python\Python310\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python310\;C:\Users\HP\AppData\Local\Programs\Python\Python313\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python313\;C:\Users\HP\AppData\Local\Programs\Python\Python37\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python37\;C:\Users\HP\AppData\Local\Microsoft\WindowsApps;C:\Users\HP\AppData\Local\Programs\Microsoft VS Code\bin;C:\Users\HP\AppData\Local\Android\Sdk\cmdline-tools\latest\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Users\HP\AppData\Roaming\npm;C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\bin;C:\apache-maven-3.9.5\bin;;C:\Users\HP\AppData\Local\Programs\DockerDesktop\resources\bin
[DEBUG] env.PATHEXT: .COM;.EXE;.BAT;.CMD;.VBS;.VBE;.JS;.JSE;.WSF;.WSH;.MSC;.CPL
[DEBUG] env.PROCESSOR_ARCHITECTURE: AMD64
[DEBUG] env.PROCESSOR_IDENTIFIER: Intel64 Family 6 Model 154 Stepping 3, GenuineIntel
[DEBUG] env.PROCESSOR_LEVEL: 6
[DEBUG] env.PROCESSOR_REVISION: 9a03
[DEBUG] env.PROCESS_LAUNCHED_BY_CW: 1
[DEBUG] env.PROCESS_LAUNCHED_BY_Q: 1
[DEBUG] env.PROGRAMDATA: C:\ProgramData
[DEBUG] env.PROGRAMFILES: C:\Program Files
[DEBUG] env.PROGRAMFILES(X86): C:\Program Files (x86)
[DEBUG] env.PROGRAMW6432: C:\Program Files
[DEBUG] env.PROMPT: $P$G
[DEBUG] env.PSEXECUTIONPOLICYPREFERENCE: Bypass
[DEBUG] env.PSMODULEPATH: C:\Users\HP\Documents\WindowsPowerShell\Modules;C:\Program Files\WindowsPowerShell\Modules;C:\WINDOWS\system32\WindowsPowerShell\v1.0\Modules
[DEBUG] env.PUBLIC: C:\Users\Public
[DEBUG] env.SESSIONNAME: Console
[DEBUG] env.SYSTEMDRIVE: C:
[DEBUG] env.SYSTEMROOT: C:\WINDOWS
[DEBUG] env.TEMP: C:\Users\HP\AppData\Local\Temp
[DEBUG] env.TERM: xterm
[DEBUG] env.TERMINAL_EMULATOR: JetBrains-JediTerm
[DEBUG] env.TERM_SESSION_ID: 3322fd1a-55b2-4418-85aa-9ad283f819dd
[DEBUG] env.TMP: C:\Users\HP\AppData\Local\Temp
[DEBUG] env.USERDOMAIN: DESKTOP-G2NNKQU
[DEBUG] env.USERDOMAIN_ROAMINGPROFILE: DESKTOP-G2NNKQU
[DEBUG] env.USERNAME: HP
[DEBUG] env.USERPROFILE: C:\Users\HP
[DEBUG] env.WDIR: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.WINDIR: C:\WINDOWS
[DEBUG] env.ZES_ENABLE_SYSMAN: 1
[DEBUG] env.__MVNW_CMD__: C:\Users\HP/.m2/wrapper/dists/apache-maven-3.9.6/0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476/bin/mvn.cmd
[DEBUG] env.__PSLOCKDOWNPOLICY: 0
[DEBUG] file.encoding: UTF-8
[DEBUG] file.separator: \
[DEBUG] flyway.version: 11.7.2
[DEBUG] freemarker.version: 2.3.34
[DEBUG] git-commit-id-maven-plugin.version: 9.0.2
[DEBUG] glassfish-jaxb.version: 4.0.6
[DEBUG] glassfish-jstl.version: 3.0.1
[DEBUG] graphql-java.version: 24.3
[DEBUG] groovy.version: 4.0.29
[DEBUG] gson.version: 2.13.2
[DEBUG] h2.version: 2.3.232
[DEBUG] hamcrest.version: 3.0
[DEBUG] hazelcast.version: 5.5.0
[DEBUG] hibernate-validator.version: 8.0.3.Final
[DEBUG] hibernate.version: 6.6.39.Final
[DEBUG] hikaricp.version: 6.3.3
[DEBUG] hsqldb.version: 2.7.3
[DEBUG] htmlunit.version: 4.11.1
[DEBUG] httpasyncclient.version: 4.1.5
[DEBUG] httpclient5.version: 5.5.1
[DEBUG] httpcore.version: 4.4.16
[DEBUG] httpcore5.version: 5.3.6
[DEBUG] infinispan.version: 15.2.6.Final
[DEBUG] influxdb-java.version: 2.25
[DEBUG] jackson-bom.version: 2.19.4
[DEBUG] jakarta-activation.version: 2.1.4
[DEBUG] jakarta-annotation.version: 2.1.1
[DEBUG] jakarta-inject.version: 2.0.1
[DEBUG] jakarta-jms.version: 3.1.0
[DEBUG] jakarta-json-bind.version: 3.0.1
[DEBUG] jakarta-json.version: 2.1.3
[DEBUG] jakarta-mail.version: 2.1.5
[DEBUG] jakarta-management.version: 1.1.4
[DEBUG] jakarta-persistence.version: 3.1.0
[DEBUG] jakarta-servlet-jsp-jstl.version: 3.0.2
[DEBUG] jakarta-servlet.version: 6.0.0
[DEBUG] jakarta-transaction.version: 2.0.1
[DEBUG] jakarta-validation.version: 3.0.2
[DEBUG] jakarta-websocket.version: 2.1.1
[DEBUG] jakarta-ws-rs.version: 3.1.0
[DEBUG] jakarta-xml-bind.version: 4.0.4
[DEBUG] jakarta-xml-soap.version: 3.0.2
[DEBUG] jakarta-xml-ws.version: 4.0.2
[DEBUG] janino.version: 3.1.12
[DEBUG] java.class.path: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\boot\plexus-classworlds-2.7.0.jar
[DEBUG] java.class.version: 65.0
[DEBUG] java.home: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot
[DEBUG] java.io.tmpdir: C:\Users\HP\AppData\Local\Temp\
[DEBUG] java.library.path: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin;C:\WINDOWS\Sun\Java\bin;C:\WINDOWS\system32;C:\WINDOWS;C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin;C:\Program Files (x86)\Common Files\Intel\Shared Files\cpp\bin\Intel64;C:\WINDOWS\system32;C:\WINDOWS;C:\WINDOWS\System32\Wbem;C:\WINDOWS\System32\WindowsPowerShell\v1.0\;C:\WINDOWS\System32\OpenSSH\;C:\xampp\php;C:\Program Files\Git\cmd;C:\ProgramData\chocolatey\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Program Files\nodejs\;C:\ffmpeg\bin;C:\Users\HP\AppData\Local\Programs\Python\Python310\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python310\;C:\Users\HP\AppData\Local\Programs\Python\Python313\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python313\;C:\Users\HP\AppData\Local\Programs\Python\Python37\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python37\;C:\Users\HP\AppData\Local\Microsoft\WindowsApps;C:\Users\HP\AppData\Local\Programs\Microsoft VS Code\bin;C:\Users\HP\AppData\Local\Android\Sdk\cmdline-tools\latest\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Users\HP\AppData\Roaming\npm;C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\bin;C:\apache-maven-3.9.5\bin;;C:\Users\HP\AppData\Local\Programs\DockerDesktop\resources\bin;.
[DEBUG] java.runtime.name: OpenJDK Runtime Environment
[DEBUG] java.runtime.version: 21.0.6+7-LTS
[DEBUG] java.specification.name: Java Platform API Specification
[DEBUG] java.specification.vendor: Oracle Corporation
[DEBUG] java.specification.version: 21
[DEBUG] java.vendor: Eclipse Adoptium
[DEBUG] java.vendor.url: https://adoptium.net/
[DEBUG] java.vendor.url.bug: https://github.com/adoptium/adoptium-support/issues
[DEBUG] java.vendor.version: Temurin-21.0.6+7
[DEBUG] java.version: 21.0.6
[DEBUG] java.version.date: 2025-01-21
[DEBUG] java.vm.compressedOopsMode: Zero based
[DEBUG] java.vm.info: mixed mode, sharing
[DEBUG] java.vm.name: OpenJDK 64-Bit Server VM
[DEBUG] java.vm.specification.name: Java Virtual Machine Specification
[DEBUG] java.vm.specification.vendor: Oracle Corporation
[DEBUG] java.vm.specification.version: 21
[DEBUG] java.vm.vendor: Eclipse Adoptium
[DEBUG] java.vm.version: 21.0.6+7-LTS
[DEBUG] javax-cache.version: 1.1.1
[DEBUG] javax-money.version: 1.1
[DEBUG] jaxen.version: 2.0.0
[DEBUG] jaybird.version: 6.0.3
[DEBUG] jboss-logging.version: 3.6.1.Final
[DEBUG] jdk.debug: release
[DEBUG] jdom2.version: 2.0.6.1
[DEBUG] jedis.version: 6.0.0
[DEBUG] jersey.version: 3.1.11
[DEBUG] jetty-reactive-httpclient.version: 4.0.13
[DEBUG] jetty.version: 12.0.31
[DEBUG] jmustache.version: 1.16
[DEBUG] jooq.version: 3.19.29
[DEBUG] json-path.version: 2.9.0
[DEBUG] json-smart.version: 2.5.2
[DEBUG] jsonassert.version: 1.5.3
[DEBUG] jtds.version: 1.3.1
[DEBUG] junit-jupiter.version: 5.12.2
[DEBUG] junit.version: 4.13.2
[DEBUG] kafka.version: 3.9.1
[DEBUG] kotlin-coroutines.version: 1.8.1
[DEBUG] kotlin-serialization.version: 1.6.3
[DEBUG] kotlin.version: 1.9.25
[DEBUG] lettuce.version: 6.6.0.RELEASE
[DEBUG] library.jansi.path: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\lib\jansi-native
[DEBUG] line.separator: 

[DEBUG] liquibase.version: 4.31.1
[DEBUG] log4j2.version: 2.24.3
[DEBUG] logback.version: 1.5.22
[DEBUG] lombok.version: 1.18.42
[DEBUG] mariadb.version: 3.5.7
[DEBUG] maven-antrun-plugin.version: 3.1.0
[DEBUG] maven-assembly-plugin.version: 3.7.1
[DEBUG] maven-clean-plugin.version: 3.4.1
[DEBUG] maven-compiler-plugin.version: 3.14.1
[DEBUG] maven-dependency-plugin.version: 3.8.1
[DEBUG] maven-deploy-plugin.version: 3.1.4
[DEBUG] maven-enforcer-plugin.version: 3.5.0
[DEBUG] maven-failsafe-plugin.version: 3.5.4
[DEBUG] maven-help-plugin.version: 3.5.1
[DEBUG] maven-install-plugin.version: 3.1.4
[DEBUG] maven-invoker-plugin.version: 3.9.1
[DEBUG] maven-jar-plugin.version: 3.4.2
[DEBUG] maven-javadoc-plugin.version: 3.11.3
[DEBUG] maven-resources-plugin.version: 3.3.1
[DEBUG] maven-shade-plugin.version: 3.6.1
[DEBUG] maven-source-plugin.version: 3.3.1
[DEBUG] maven-surefire-plugin.version: 3.5.4
[DEBUG] maven-war-plugin.version: 3.4.0
[DEBUG] maven.build.timestamp: 2026-09-21T17:53:08Z
[DEBUG] maven.build.version: Apache Maven 3.9.6 (bc0240f3c744dd6b6ec2920b3cd08dcc295161ae)
[DEBUG] maven.compiler.release: 21
[DEBUG] maven.conf: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476/conf
[DEBUG] maven.home: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476
[DEBUG] maven.multiModuleProjectDirectory: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] maven.version: 3.9.6
[DEBUG] micrometer-tracing.version: 1.5.7
[DEBUG] micrometer.version: 1.15.7
[DEBUG] mockito.version: 5.17.0
[DEBUG] mongodb.version: 5.5.2
[DEBUG] mssql-jdbc.version: 12.10.2.jre11
[DEBUG] mysql.version: 9.5.0
[DEBUG] native-build-tools-plugin.version: 0.10.6
[DEBUG] native.encoding: Cp1252
[DEBUG] nekohtml.version: 1.9.22
[DEBUG] neo4j-java-driver.version: 5.28.10
[DEBUG] netty.version: 4.1.130.Final
[DEBUG] opentelemetry.version: 1.49.0
[DEBUG] oracle-database.version: 23.7.0.25.01
[DEBUG] oracle-r2dbc.version: 1.3.0
[DEBUG] os.arch: amd64
[DEBUG] os.name: Windows 11
[DEBUG] os.version: 10.0
[DEBUG] path.separator: ;
[DEBUG] pooled-jms.version: 3.1.8
[DEBUG] postgresql.version: 42.7.8
[DEBUG] project.baseUri: file:/C:/Users/HP/Documents/SpringBootPOSV2/backend/
[DEBUG] project.build.sourceEncoding: UTF-8
[DEBUG] project.reporting.outputEncoding: UTF-8
[DEBUG] prometheus-client.version: 1.3.10
[DEBUG] prometheus-simpleclient.version: 0.16.0
[DEBUG] pulsar-reactive.version: 0.6.0
[DEBUG] pulsar.version: 4.0.8
[DEBUG] quartz.version: 2.5.2
[DEBUG] querydsl.version: 5.1.0
[DEBUG] r2dbc-h2.version: 1.0.1.RELEASE
[DEBUG] r2dbc-mariadb.version: 1.3.0
[DEBUG] r2dbc-mssql.version: 1.0.3.RELEASE
[DEBUG] r2dbc-mysql.version: 1.4.1
[DEBUG] r2dbc-pool.version: 1.0.2.RELEASE
[DEBUG] r2dbc-postgresql.version: 1.0.9.RELEASE
[DEBUG] r2dbc-proxy.version: 1.1.6.RELEASE
[DEBUG] r2dbc-spi.version: 1.0.0.RELEASE
[DEBUG] rabbit-amqp-client.version: 5.25.0
[DEBUG] rabbit-stream-client.version: 0.23.0
[DEBUG] reactive-streams.version: 1.0.4
[DEBUG] reactor-bom.version: 2024.0.13
[DEBUG] resource.delimiter: @
[DEBUG] rest-assured.version: 5.5.6
[DEBUG] rsocket.version: 1.1.5
[DEBUG] rxjava3.version: 3.1.12
[DEBUG] saaj-impl.version: 3.0.4
[DEBUG] selenium-htmlunit.version: 4.30.0
[DEBUG] selenium.version: 4.31.0
[DEBUG] sendgrid.version: 4.10.3
[DEBUG] slf4j.version: 2.0.17
[DEBUG] snakeyaml.version: 2.4
[DEBUG] spring-amqp.version: 3.2.8
[DEBUG] spring-authorization-server.version: 1.5.5
[DEBUG] spring-batch.version: 5.2.4
[DEBUG] spring-boot.run.main-class: ${start-class}
[DEBUG] spring-data-bom.version: 2025.0.7
[DEBUG] spring-framework.version: 6.2.15
[DEBUG] spring-graphql.version: 1.4.4
[DEBUG] spring-hateoas.version: 2.5.1
[DEBUG] spring-integration.version: 6.5.5
[DEBUG] spring-kafka.version: 3.3.11
[DEBUG] spring-ldap.version: 3.3.5
[DEBUG] spring-pulsar.version: 1.2.13
[DEBUG] spring-restdocs.version: 3.0.5
[DEBUG] spring-retry.version: 2.0.12
[DEBUG] spring-security.version: 6.5.7
[DEBUG] spring-session.version: 3.5.4
[DEBUG] spring-ws.version: 4.1.2
[DEBUG] sqlite-jdbc.version: 3.49.1.0
[DEBUG] stderr.encoding: cp437
[DEBUG] stdout.encoding: cp437
[DEBUG] sun.arch.data.model: 64
[DEBUG] sun.boot.library.path: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin
[DEBUG] sun.cpu.endian: little
[DEBUG] sun.cpu.isalist: amd64
[DEBUG] sun.io.unicode.encoding: UnicodeLittle
[DEBUG] sun.java.command: org.codehaus.plexus.classworlds.launcher.Launcher clean test -X
[DEBUG] sun.java.launcher: SUN_STANDARD
[DEBUG] sun.jnu.encoding: Cp1252
[DEBUG] sun.management.compiler: HotSpot 64-Bit Tiered Compilers
[DEBUG] sun.os.patch.level:
[DEBUG] testcontainers-redis-module.version: 2.2.4
[DEBUG] testcontainers.version: 1.21.4
[DEBUG] thymeleaf-extras-data-attribute.version: 2.0.1
[DEBUG] thymeleaf-extras-springsecurity.version: 3.1.3.RELEASE
[DEBUG] thymeleaf-layout-dialect.version: 3.4.0
[DEBUG] thymeleaf.version: 3.1.3.RELEASE
[DEBUG] tomcat.version: 10.1.50
[DEBUG] unboundid-ldapsdk.version: 7.0.4
[DEBUG] undertow.version: 2.3.20.Final
[DEBUG] user.country: US
[DEBUG] user.dir: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] user.home: C:\Users\HP
[DEBUG] user.language: en
[DEBUG] user.name: HP
[DEBUG] user.script:
[DEBUG] user.variant:
[DEBUG] versions-maven-plugin.version: 2.18.0
[DEBUG] vibur.version: 26.0
[DEBUG] webjars-locator-core.version: 0.59
[DEBUG] webjars-locator-lite.version: 1.1.2
[DEBUG] wsdl4j.version: 1.6.3
[DEBUG] xml-maven-plugin.version: 1.1.0
[DEBUG] xmlunit2.version: 2.10.4
[DEBUG] yasson.version: 3.0.4
[DEBUG] zipkin-reporter.version: 3.5.1
[DEBUG] Using 'UTF-8' encoding to copy filtered resources.
[DEBUG] Using 'UTF-8' encoding to copy filtered properties files.
[DEBUG] resource with targetPath null
directory C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources
excludes []
includes [**/application*.yml, **/application*.yaml, **/application*.properties]
[DEBUG] ignoreDelta true
[INFO] Copying 1 resource from src\main\resources to target\classes
[DEBUG] Copying file application.properties
[DEBUG] file application.properties has a filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource 'application.properties'.
[DEBUG] filtering C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\application.properties to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\application.properties
[DEBUG] resource with targetPath null
directory C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources
excludes [**/application*.yml, **/application*.yaml, **/application*.properties]
includes []
[DEBUG] ignoreDelta true
[INFO] Copying 9 resources from src\main\resources to target\classes
[DEBUG] Copying file banner.txt
[DEBUG] file banner.txt has a filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource 'banner.txt'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\banner.txt to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\banner.txt
[DEBUG] Copying file static\uploads\534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg
[DEBUG] file 534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource '534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\534b8342-b38a-4c6e-8e87-96546a6e69a2_download_2.jpg
[DEBUG] Copying file static\uploads\6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] file 6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource '6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\6dae430a-e5c7-4ba3-b40b-16b6279c994c_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] Copying file static\uploads\7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] file 7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource '7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\7cad2cf7-f39b-49cb-a206-ba08010f4cfc_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] Copying file static\uploads\7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg
[DEBUG] file 7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource '7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\7fdf418e-20aa-439d-bc58-bbd5e01b820a_c22404fd59870e99c4f3a9411a35759d.jpg
[DEBUG] Copying file static\uploads\b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg
[DEBUG] file b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource 'b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\b7668476-2192-4d9e-a628-1f59a7e41c4b_c22404fd59870e99c4f3a9411a35759d.jpg
[DEBUG] Copying file static\uploads\d4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] file d4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource 'd4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\d4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\d4efe4ed-1ba3-4073-96cd-ed78a959e002_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] Copying file static\uploads\d58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] file d58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource 'd58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\d58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\d58d843f-8753-4d75-8db0-409f88b255ef_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] Copying file static\uploads\eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] file eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg has a non filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource 'eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\resources\static\uploads\eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\static\uploads\eee4a3f4-b0f9-4889-ab8a-570c03720e55_Nha_cua_Mi_coffee_photoshoot.jpg
[DEBUG] no user filter components
[INFO]
[INFO] --- compiler:3.13.0:compile (default-compile) @ billingsoftware ---
[DEBUG] Using mirror maven-default-http-blocker (http://0.0.0.0/) for apache.snapshots (http://repository.apache.org/snapshots).
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=27600, ConflictMarker.markTime=20099, ConflictMarker.nodeCount=22, ConflictIdSorter.graphTime=10200, ConflictIdSorter.topsortTime=20700, ConflictIdSorter.conflictIdCount=14, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=204900, ConflictResolver.conflictItemCount=22, DfDependencyCollector.collectTime=72464100, DfDependencyCollector.transformTime=304200}
[DEBUG] org.apache.maven.plugins:maven-compiler-plugin:jar:3.13.0
[DEBUG]    org.apache.maven.shared:maven-shared-utils:jar:3.4.2:compile
[DEBUG]       org.slf4j:slf4j-api:jar:1.7.36:compile
[DEBUG]       commons-io:commons-io:jar:2.11.0:compile
[DEBUG]    org.apache.maven.shared:maven-shared-incremental:jar:1.1:compile
[DEBUG]    org.codehaus.plexus:plexus-java:jar:1.2.0:compile
[DEBUG]       org.ow2.asm:asm:jar:9.6:compile
[DEBUG]       com.thoughtworks.qdox:qdox:jar:2.0.3:compile
[DEBUG]    org.codehaus.plexus:plexus-compiler-api:jar:2.15.0:compile
[DEBUG]    org.codehaus.plexus:plexus-compiler-manager:jar:2.15.0:compile
[DEBUG]       javax.inject:javax.inject:jar:1:compile
[DEBUG]       org.codehaus.plexus:plexus-xml:jar:3.0.0:compile (version managed from default)
[DEBUG]    org.codehaus.plexus:plexus-compiler-javac:jar:2.15.0:runtime
[DEBUG]    org.codehaus.plexus:plexus-utils:jar:4.0.0:compile
[DEBUG] Created new class realm plugin>org.apache.maven.plugins:maven-compiler-plugin:3.13.0
[DEBUG] Importing foreign packages into class realm plugin>org.apache.maven.plugins:maven-compiler-plugin:3.13.0
[DEBUG]   Imported:  < maven.api
[DEBUG] Populating class realm plugin>org.apache.maven.plugins:maven-compiler-plugin:3.13.0
[DEBUG]   Included: org.apache.maven.plugins:maven-compiler-plugin:jar:3.13.0
[DEBUG]   Included: org.apache.maven.shared:maven-shared-utils:jar:3.4.2
[DEBUG]   Included: commons-io:commons-io:jar:2.11.0
[DEBUG]   Included: org.apache.maven.shared:maven-shared-incremental:jar:1.1
[DEBUG]   Included: org.codehaus.plexus:plexus-java:jar:1.2.0
[DEBUG]   Included: org.ow2.asm:asm:jar:9.6
[DEBUG]   Included: com.thoughtworks.qdox:qdox:jar:2.0.3
[DEBUG]   Included: org.codehaus.plexus:plexus-compiler-api:jar:2.15.0
[DEBUG]   Included: org.codehaus.plexus:plexus-compiler-manager:jar:2.15.0
[DEBUG]   Included: org.codehaus.plexus:plexus-xml:jar:3.0.0
[DEBUG]   Included: org.codehaus.plexus:plexus-compiler-javac:jar:2.15.0
[DEBUG]   Included: org.codehaus.plexus:plexus-utils:jar:4.0.0
[DEBUG] Loading mojo org.apache.maven.plugins:maven-compiler-plugin:3.13.0:compile from plugin realm ClassRealm[plugin>org.apache.maven.plugins:maven-compiler-plugin:3.13.0, parent: jdk.internal.loader.ClassLoaders$AppClassLoader@33909752]
[DEBUG] Configuring mojo execution 'org.apache.maven.plugins:maven-compiler-plugin:3.13.0:compile:default-compile' with basic configurator -->
[DEBUG]   (s) groupId = org.projectlombok
[DEBUG]   (s) artifactId = lombok
[DEBUG]   (s) version = 1.18.36
[DEBUG]   (s) groupId = org.springframework.boot
[DEBUG]   (s) artifactId = spring-boot-configuration-processor
[DEBUG]   (s) version = 3.5.9
[DEBUG]   (f) annotationProcessorPaths = [org.projectlombok:lombok:1.18.36.jar, org.springframework.boot:spring-boot-configuration-processor:3.5.9.jar]
[DEBUG]   (f) annotationProcessorPathsUseDepMgmt = false
[DEBUG]   (f) basedir = C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG]   (f) buildDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target
[DEBUG]   (f) compilePath = [C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar, C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar, C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar, C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar, C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar, C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar, C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar, C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar, C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar, C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar, C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar, C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar, C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar, C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar, C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar, C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar, C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar, C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar, C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar, C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar, C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar, C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar, C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar, C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar, C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar, C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar, C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar, C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar, C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar, C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar, C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar, C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar, C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar, C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar, C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar, C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar, C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar, C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar, C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar, C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar, C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar, C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar, C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar, C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar, C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar, C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar, C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar, C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar, C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar, C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar, C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar, C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar, C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar, C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar, C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar, C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar]
[DEBUG]   (f) compileSourceRoots = [C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java]
[DEBUG]   (f) compilerId = javac
[DEBUG]   (f) createMissingPackageInfoClass = true
[DEBUG]   (f) debug = true
[DEBUG]   (f) debugFileName = javac
[DEBUG]   (f) enablePreview = false
[DEBUG]   (f) encoding = UTF-8
[DEBUG]   (f) failOnError = true
[DEBUG]   (f) failOnWarning = false
[DEBUG]   (f) fileExtensions = [jar, class]
[DEBUG]   (f) forceJavacCompilerUse = false
[DEBUG]   (f) forceLegacyJavacApi = false
[DEBUG]   (f) fork = false
[DEBUG]   (f) generatedSourcesDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources\annotations
[DEBUG]   (f) mojoExecution = org.apache.maven.plugins:maven-compiler-plugin:3.13.0:compile {execution: default-compile}
[DEBUG]   (f) optimize = false
[DEBUG]   (f) outputDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG]   (f) parameters = true
[DEBUG]   (f) project = MavenProject: com.zirocraft:billingsoftware:0.0.1-SNAPSHOT @ C:\Users\HP\Documents\SpringBootPOSV2\backend\pom.xml
[DEBUG]   (f) projectArtifact = com.zirocraft:billingsoftware:jar:0.0.1-SNAPSHOT
[DEBUG]   (s) release = 21
[DEBUG]   (f) session = org.apache.maven.execution.MavenSession@3791f50e
[DEBUG]   (f) showCompilationChanges = false
[DEBUG]   (f) showDeprecation = false
[DEBUG]   (f) showWarnings = true
[DEBUG]   (f) skipMultiThreadWarning = false
[DEBUG]   (f) source = 1.8
[DEBUG]   (f) staleMillis = 0
[DEBUG]   (s) target = 1.8
[DEBUG]   (f) useIncrementalCompilation = true
[DEBUG]   (f) verbose = false
[DEBUG] -- end configuration --
[DEBUG] Using compiler 'javac'.
[DEBUG] Adding C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources\annotations to compile source roots:
C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java
[DEBUG] New compile source roots:
C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java
C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources\annotations
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=20400, ConflictMarker.markTime=14899, ConflictMarker.nodeCount=3, ConflictIdSorter.graphTime=14000, ConflictIdSorter.topsortTime=8700, ConflictIdSorter.conflictIdCount=2, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=62100, ConflictResolver.conflictItemCount=2, DfDependencyCollector.collectTime=4956800, DfDependencyCollector.transformTime=137000}
[DEBUG] CompilerReuseStrategy: reuseCreated
[DEBUG] useIncrementalCompilation enabled
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\AuthController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\OrderServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\util\ShiftCleanupTask.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\UserService.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\OrderEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\OrderItemEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\ItemController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\WebConfig.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\OrderRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\OpenAPIConfig.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\event\OrderEvent.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\PaymentMethod.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\FulfillmentStatus.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\ItemRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\ShiftServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\BillingsoftwareApplication.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\RateLimitConfig.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\WebSocketConfig.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\AuditLogRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\DashboardSummaryDTO.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\StockLedgerRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\RecipeServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\PaginatedResponse.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\CategoryRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ApiResponse.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\OrderController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\CategoryEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\TopProductDTO.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\SettingRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\CategoryResponse.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\ItemEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\AuthResponse.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\TransactionType.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\UserServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\CategoryController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\exception\MissingStoreContextException.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\UtilController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\CategoryServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\RecipeController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\AuditSeverity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\ExpenseEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\AuthServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\RecipeEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\CategoryRequest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\SettingEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\UserStatus.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\ExpenseRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\OrderStatus.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\FileUploadService.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\StoreRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\RecipeRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\StoreContext.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\AppUserDetailService.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\SecurityConfig.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\SettingController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\BaseTenantEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\engine\PricingEngine.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\ShiftRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\ItemServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\ItemService.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\TenantConfig.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ItemRequest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\AuditLogEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\UserResponse.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ItemResponse.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\SettingServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ApiErrorResponse.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\ShiftController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\PaymentStatus.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\exception\InvalidStoreAccessException.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\StoreEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\UserRequest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\KitchenStatus.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\filter\RateLimitFilter.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\AuditServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\FileUploadServiceImpl.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\UserRepository.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\CategoryService.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\util\SanitizerUtil.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\exception\GlobalExceptionHandler.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\UserController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\IngredientController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\util\JwtUtil.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\filter\TenantFilter.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\ShiftEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\OrderRequest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\AuthRequest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\event\OrderEventListener.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\AuditController.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\ShiftStatus.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\filter\JwtRequestFilter.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\engine\InventoryEngine.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\StockLedgerEntity.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\UserEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\BillingsoftwareApplication.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\OpenAPIConfig.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\RateLimitConfig.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\SecurityConfig.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\StoreContext.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\TenantConfig.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\WebConfig.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\WebSocketConfig.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\AuditController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\AuthController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\CategoryController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\IngredientController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\ItemController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\OrderController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\RecipeController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\SettingController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\ShiftController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\UserController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\controller\UtilController.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\engine\InventoryEngine.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\engine\PricingEngine.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\AuditLogEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\BaseTenantEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\CategoryEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\AuditSeverity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\FulfillmentStatus.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\KitchenStatus.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\OrderStatus.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\PaymentMethod.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\PaymentStatus.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\ShiftStatus.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\TransactionType.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\enums\UserStatus.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\ExpenseEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\ItemEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\OrderEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\OrderItemEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\RecipeEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\SettingEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\ShiftEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\StockLedgerEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\StoreEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\entity\UserEntity.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\event\OrderEvent.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\event\OrderEventListener.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\exception\GlobalExceptionHandler.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\exception\InvalidStoreAccessException.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\exception\MissingStoreContextException.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\filter\JwtRequestFilter.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\filter\RateLimitFilter.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\filter\TenantFilter.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ApiErrorResponse.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ApiResponse.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\AuthRequest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\AuthResponse.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\CategoryRequest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\CategoryResponse.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\DashboardSummaryDTO.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ItemRequest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\ItemResponse.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\OrderRequest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\PaginatedResponse.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\TopProductDTO.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\UserRequest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\io\UserResponse.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\AuditLogRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\CategoryRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\ExpenseRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\ItemRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\OrderRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\RecipeRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\SettingRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\ShiftRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\StockLedgerRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\StoreRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\repository\UserRepository.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\CategoryService.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\FileUploadService.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\AppUserDetailService.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\AuditServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\AuthServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\CategoryServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\FileUploadServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\ItemServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\OrderServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\RecipeServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\SettingServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\ShiftServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\impl\UserServiceImpl.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\ItemService.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\service\UserService.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\util\JwtUtil.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\util\SanitizerUtil.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\util\ShiftCleanupTask.java
[INFO] Recompiling the module because of changed source code.
[DEBUG] Classpath:
[DEBUG]  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar
[DEBUG]  C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar
[DEBUG] Source roots:
[DEBUG]  C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java
[DEBUG]  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources\annotations
[DEBUG] Command line options:
[DEBUG] -d C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes -classpath C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar;C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar;C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar;C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar;C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar;C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar;C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar;C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar;C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar;C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar;C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar;C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar;C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar;C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar;C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar;C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar;C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar;C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar;C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar;C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar;C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar;C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar;C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar;C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar;C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar;C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar;C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar;C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar;C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar;C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar;C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar;C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar;C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar;C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar;C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar;C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar;C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar;C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar;C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar;C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar;C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar;C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar;C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar;C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar;C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar;C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar;C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar;C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar;C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar;C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar;C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar;C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar;C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar;C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar;C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar; -sourcepath C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java;C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources\annotations; -s C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-sources\annotations -processorpath C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-configuration-processor\3.5.9\spring-boot-configuration-processor-3.5.9.jar; -g -parameters --release 21 -encoding UTF-8 -XDuseUnsharedTable=true
[DEBUG] incrementalBuildHelper#beforeRebuildExecution
[INFO] Compiling 94 source files with javac [debug parameters release 21] to target\classes
[DEBUG] incrementalBuildHelper#afterRebuildExecution
[WARNING] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/main/java/com/zirocraft/billingsoftware/entity/StoreEntity.java:[47,18] @SuperBuilder will ignore the initializing expression entirely. If you want the initializing expression to serve as default, add @Builder.Default. If it is not supposed to be settable during building, make the field final.
[INFO] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/main/java/com/zirocraft/billingsoftware/config/SecurityConfig.java: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\main\java\com\zirocraft\billingsoftware\config\SecurityConfig.java uses or overrides a deprecated API.
[INFO] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/main/java/com/zirocraft/billingsoftware/config/SecurityConfig.java: Recompile with -Xlint:deprecation for details.
[INFO]
[INFO] --- resources:3.3.1:testResources (default-testResources) @ billingsoftware ---
[DEBUG] Loading mojo org.apache.maven.plugins:maven-resources-plugin:3.3.1:testResources from plugin realm ClassRealm[plugin>org.apache.maven.plugins:maven-resources-plugin:3.3.1, parent: jdk.internal.loader.ClassLoaders$AppClassLoader@33909752]
[DEBUG] Configuring mojo execution 'org.apache.maven.plugins:maven-resources-plugin:3.3.1:testResources:default-testResources' with basic configurator -->
[DEBUG]   (f) addDefaultExcludes = true
[DEBUG]   (f) buildFilters = []
[DEBUG]   (s) delimiters = [@]
[DEBUG]   (f) encoding = UTF-8
[DEBUG]   (f) escapeWindowsPaths = true
[DEBUG]   (f) fileNameFiltering = false
[DEBUG]   (s) includeEmptyDirs = false
[DEBUG]   (s) outputDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes
[DEBUG]   (s) overwrite = false
[DEBUG]   (f) project = MavenProject: com.zirocraft:billingsoftware:0.0.1-SNAPSHOT @ C:\Users\HP\Documents\SpringBootPOSV2\backend\pom.xml
[DEBUG]   (f) propertiesEncoding = UTF-8
[DEBUG]   (s) resources = [Resource {targetPath: null, filtering: false, FileSet {directory: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\resources, PatternSet [includes: {}, excludes: {}]}}]
[DEBUG]   (f) session = org.apache.maven.execution.MavenSession@3791f50e
[DEBUG]   (f) skip = false
[DEBUG]   (f) supportMultiLineFiltering = false
[DEBUG]   (f) useBuildFilters = true
[DEBUG]   (s) useDefaultDelimiters = false
[DEBUG] -- end configuration --
[DEBUG] properties used:
[DEBUG] activemq.version: 6.1.8
[DEBUG] angus-mail.version: 2.0.5
[DEBUG] artemis.version: 2.40.0
[DEBUG] aspectj.version: 1.9.25.1
[DEBUG] assertj.version: 3.27.6
[DEBUG] awaitility.version: 4.2.2
[DEBUG] brave.version: 6.1.0
[DEBUG] build-helper-maven-plugin.version: 3.6.1
[DEBUG] byte-buddy.version: 1.17.8
[DEBUG] cache2k.version: 2.6.1.Final
[DEBUG] caffeine.version: 3.2.3
[DEBUG] cassandra-driver.version: 4.19.2
[DEBUG] classmate.version: 1.7.1
[DEBUG] classworlds.conf: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\bin\m2.conf
[DEBUG] commons-codec.version: 1.18.0
[DEBUG] commons-dbcp2.version: 2.13.0
[DEBUG] commons-lang3.version: 3.17.0
[DEBUG] commons-pool.version: 1.6
[DEBUG] commons-pool2.version: 2.12.1
[DEBUG] couchbase-client.version: 3.8.3
[DEBUG] crac.version: 1.5.0
[DEBUG] cyclonedx-maven-plugin.version: 2.9.1
[DEBUG] db2-jdbc.version: 12.1.3.0
[DEBUG] dependency-management-plugin.version: 1.1.7
[DEBUG] derby.version: 10.16.1.1
[DEBUG] ehcache3.version: 3.10.9
[DEBUG] elasticsearch-client.version: 8.18.8
[DEBUG] env.=::: ::\
[DEBUG] env.=C:: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.ALLUSERSPROFILE: C:\ProgramData
[DEBUG] env.APPDATA: C:\Users\HP\AppData\Roaming
[DEBUG] env.CHOCOLATEYINSTALL: C:\ProgramData\chocolatey
[DEBUG] env.CHOCOLATEYLASTPATHUPDATE: 133847974001661469
[DEBUG] env.CLASSWORLDS_JAR: "C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\boot\plexus-classworlds-2.7.0.jar"
[DEBUG] env.CLASSWORLDS_LAUNCHER: org.codehaus.plexus.classworlds.launcher.Launcher
[DEBUG] env.COMMONPROGRAMFILES: C:\Program Files\Common Files
[DEBUG] env.COMMONPROGRAMFILES(X86): C:\Program Files (x86)\Common Files
[DEBUG] env.COMMONPROGRAMW6432: C:\Program Files\Common Files
[DEBUG] env.COMPUTERNAME: DESKTOP-G2NNKQU
[DEBUG] env.COMSPEC: C:\WINDOWS\system32\cmd.exe
[DEBUG] env.C_EM64T_REDIST11: C:\Program Files (x86)\Common Files\Intel\Shared Files\cpp\
[DEBUG] env.DRIVERDATA: C:\Windows\System32\Drivers\DriverData
[DEBUG] env.EFC_10600_1262719628: 1
[DEBUG] env.EFC_10600_1592913036: 1
[DEBUG] env.EFC_10600_2283032206: 1
[DEBUG] env.EFC_10600_2775293581: 1
[DEBUG] env.EFC_10600_3789132940: 1
[DEBUG] env.ERROR_CODE: 0
[DEBUG] env.EXEC_DIR: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.FIG_TERM: 1
[DEBUG] env.FPS_BROWSER_APP_PROFILE_STRING: Internet Explorer
[DEBUG] env.FPS_BROWSER_USER_PROFILE_STRING: Default
[DEBUG] env.HOMEDRIVE: C:
[DEBUG] env.HOMEPATH: \Users\HP
[DEBUG] env.IGCCSVC_DB: AQAAANCMnd8BFdERjHoAwE/Cl+sBAAAADHSpa4XoeU+E5O6xknOUwQQAAAACAAAAAAAQZgAAAAEAACAAAAANl0ZsAysbz+LCYT1YvCvN8kmfFeqrE6bHLGkTPJgDiAAAAAAOgAAAAAIAACAAAACOYDTPe+O4kBFBtNhX5Idtf1/FhW2HxmiZBIEulVlpyGAAAADOdwMw5FMTNWD9K2uDnuQ1L3DwtD7Bfm+ThcBwq9j1FLb8IbIeDEUkDdryO+HvVr90166ZmA0stQ+77uFWOb1PLuIk8+jUIbC1rAdmknkTLdggrOEw5MLJ1CV3/UQA2vBAAAAATE0peG3EfmPFQ41a0TngA9igAsOf9sKTTMGjnzzeZPe2L564jdk0omw4N2FbEFbUiPfqB//I5zw49AeiQ0MBiQ==
[DEBUG] env.INTELLIJ IDEA: C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\bin
[DEBUG] env.INTELLIJ_TERMINAL_COMMAND_BLOCKS_REWORKED: 1
[DEBUG] env.JAVACMD: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin\java.exe
[DEBUG] env.JVMCONFIG: \.mvn\jvm.config
[DEBUG] env.LOCALAPPDATA: C:\Users\HP\AppData\Local
[DEBUG] env.LOGONSERVER: \\DESKTOP-G2NNKQU
[DEBUG] env.MAVEN_CMD_LINE_ARGS: clean test -X
[DEBUG] env.MAVEN_HOME: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476
[DEBUG] env.MAVEN_PROJECTBASEDIR: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.NUMBER_OF_PROCESSORS: 16
[DEBUG] env.ONEDRIVE: C:\Users\HP\OneDrive
[DEBUG] env.ONEDRIVECONSUMER: C:\Users\HP\OneDrive
[DEBUG] env.OS: Windows_NT
[DEBUG] env.PATH: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin;C:\Program Files (x86)\Common Files\Intel\Shared Files\cpp\bin\Intel64;C:\WINDOWS\system32;C:\WINDOWS;C:\WINDOWS\System32\Wbem;C:\WINDOWS\System32\WindowsPowerShell\v1.0\;C:\WINDOWS\System32\OpenSSH\;C:\xampp\php;C:\Program Files\Git\cmd;C:\ProgramData\chocolatey\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Program Files\nodejs\;C:\ffmpeg\bin;C:\Users\HP\AppData\Local\Programs\Python\Python310\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python310\;C:\Users\HP\AppData\Local\Programs\Python\Python313\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python313\;C:\Users\HP\AppData\Local\Programs\Python\Python37\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python37\;C:\Users\HP\AppData\Local\Microsoft\WindowsApps;C:\Users\HP\AppData\Local\Programs\Microsoft VS Code\bin;C:\Users\HP\AppData\Local\Android\Sdk\cmdline-tools\latest\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Users\HP\AppData\Roaming\npm;C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\bin;C:\apache-maven-3.9.5\bin;;C:\Users\HP\AppData\Local\Programs\DockerDesktop\resources\bin
[DEBUG] env.PATHEXT: .COM;.EXE;.BAT;.CMD;.VBS;.VBE;.JS;.JSE;.WSF;.WSH;.MSC;.CPL
[DEBUG] env.PROCESSOR_ARCHITECTURE: AMD64
[DEBUG] env.PROCESSOR_IDENTIFIER: Intel64 Family 6 Model 154 Stepping 3, GenuineIntel
[DEBUG] env.PROCESSOR_LEVEL: 6
[DEBUG] env.PROCESSOR_REVISION: 9a03
[DEBUG] env.PROCESS_LAUNCHED_BY_CW: 1
[DEBUG] env.PROCESS_LAUNCHED_BY_Q: 1
[DEBUG] env.PROGRAMDATA: C:\ProgramData
[DEBUG] env.PROGRAMFILES: C:\Program Files
[DEBUG] env.PROGRAMFILES(X86): C:\Program Files (x86)
[DEBUG] env.PROGRAMW6432: C:\Program Files
[DEBUG] env.PROMPT: $P$G
[DEBUG] env.PSEXECUTIONPOLICYPREFERENCE: Bypass
[DEBUG] env.PSMODULEPATH: C:\Users\HP\Documents\WindowsPowerShell\Modules;C:\Program Files\WindowsPowerShell\Modules;C:\WINDOWS\system32\WindowsPowerShell\v1.0\Modules
[DEBUG] env.PUBLIC: C:\Users\Public
[DEBUG] env.SESSIONNAME: Console
[DEBUG] env.SYSTEMDRIVE: C:
[DEBUG] env.SYSTEMROOT: C:\WINDOWS
[DEBUG] env.TEMP: C:\Users\HP\AppData\Local\Temp
[DEBUG] env.TERM: xterm
[DEBUG] env.TERMINAL_EMULATOR: JetBrains-JediTerm
[DEBUG] env.TERM_SESSION_ID: 3322fd1a-55b2-4418-85aa-9ad283f819dd
[DEBUG] env.TMP: C:\Users\HP\AppData\Local\Temp
[DEBUG] env.USERDOMAIN: DESKTOP-G2NNKQU
[DEBUG] env.USERDOMAIN_ROAMINGPROFILE: DESKTOP-G2NNKQU
[DEBUG] env.USERNAME: HP
[DEBUG] env.USERPROFILE: C:\Users\HP
[DEBUG] env.WDIR: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] env.WINDIR: C:\WINDOWS
[DEBUG] env.ZES_ENABLE_SYSMAN: 1
[DEBUG] env.__MVNW_CMD__: C:\Users\HP/.m2/wrapper/dists/apache-maven-3.9.6/0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476/bin/mvn.cmd
[DEBUG] env.__PSLOCKDOWNPOLICY: 0
[DEBUG] file.encoding: UTF-8
[DEBUG] file.separator: \
[DEBUG] flyway.version: 11.7.2
[DEBUG] freemarker.version: 2.3.34
[DEBUG] git-commit-id-maven-plugin.version: 9.0.2
[DEBUG] glassfish-jaxb.version: 4.0.6
[DEBUG] glassfish-jstl.version: 3.0.1
[DEBUG] graphql-java.version: 24.3
[DEBUG] groovy.version: 4.0.29
[DEBUG] gson.version: 2.13.2
[DEBUG] h2.version: 2.3.232
[DEBUG] hamcrest.version: 3.0
[DEBUG] hazelcast.version: 5.5.0
[DEBUG] hibernate-validator.version: 8.0.3.Final
[DEBUG] hibernate.version: 6.6.39.Final
[DEBUG] hikaricp.version: 6.3.3
[DEBUG] hsqldb.version: 2.7.3
[DEBUG] htmlunit.version: 4.11.1
[DEBUG] httpasyncclient.version: 4.1.5
[DEBUG] httpclient5.version: 5.5.1
[DEBUG] httpcore.version: 4.4.16
[DEBUG] httpcore5.version: 5.3.6
[DEBUG] infinispan.version: 15.2.6.Final
[DEBUG] influxdb-java.version: 2.25
[DEBUG] jackson-bom.version: 2.19.4
[DEBUG] jakarta-activation.version: 2.1.4
[DEBUG] jakarta-annotation.version: 2.1.1
[DEBUG] jakarta-inject.version: 2.0.1
[DEBUG] jakarta-jms.version: 3.1.0
[DEBUG] jakarta-json-bind.version: 3.0.1
[DEBUG] jakarta-json.version: 2.1.3
[DEBUG] jakarta-mail.version: 2.1.5
[DEBUG] jakarta-management.version: 1.1.4
[DEBUG] jakarta-persistence.version: 3.1.0
[DEBUG] jakarta-servlet-jsp-jstl.version: 3.0.2
[DEBUG] jakarta-servlet.version: 6.0.0
[DEBUG] jakarta-transaction.version: 2.0.1
[DEBUG] jakarta-validation.version: 3.0.2
[DEBUG] jakarta-websocket.version: 2.1.1
[DEBUG] jakarta-ws-rs.version: 3.1.0
[DEBUG] jakarta-xml-bind.version: 4.0.4
[DEBUG] jakarta-xml-soap.version: 3.0.2
[DEBUG] jakarta-xml-ws.version: 4.0.2
[DEBUG] janino.version: 3.1.12
[DEBUG] java.class.path: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\boot\plexus-classworlds-2.7.0.jar
[DEBUG] java.class.version: 65.0
[DEBUG] java.home: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot
[DEBUG] java.io.tmpdir: C:\Users\HP\AppData\Local\Temp\
[DEBUG] java.library.path: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin;C:\WINDOWS\Sun\Java\bin;C:\WINDOWS\system32;C:\WINDOWS;C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin;C:\Program Files (x86)\Common Files\Intel\Shared Files\cpp\bin\Intel64;C:\WINDOWS\system32;C:\WINDOWS;C:\WINDOWS\System32\Wbem;C:\WINDOWS\System32\WindowsPowerShell\v1.0\;C:\WINDOWS\System32\OpenSSH\;C:\xampp\php;C:\Program Files\Git\cmd;C:\ProgramData\chocolatey\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Program Files\nodejs\;C:\ffmpeg\bin;C:\Users\HP\AppData\Local\Programs\Python\Python310\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python310\;C:\Users\HP\AppData\Local\Programs\Python\Python313\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python313\;C:\Users\HP\AppData\Local\Programs\Python\Python37\Scripts\;C:\Users\HP\AppData\Local\Programs\Python\Python37\;C:\Users\HP\AppData\Local\Microsoft\WindowsApps;C:\Users\HP\AppData\Local\Programs\Microsoft VS Code\bin;C:\Users\HP\AppData\Local\Android\Sdk\cmdline-tools\latest\bin;%NVM_HOME%;%NVM_SYMLINK%;C:\Users\HP\AppData\Roaming\npm;C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\bin;C:\apache-maven-3.9.5\bin;;C:\Users\HP\AppData\Local\Programs\DockerDesktop\resources\bin;.
[DEBUG] java.runtime.name: OpenJDK Runtime Environment
[DEBUG] java.runtime.version: 21.0.6+7-LTS
[DEBUG] java.specification.name: Java Platform API Specification
[DEBUG] java.specification.vendor: Oracle Corporation
[DEBUG] java.specification.version: 21
[DEBUG] java.vendor: Eclipse Adoptium
[DEBUG] java.vendor.url: https://adoptium.net/
[DEBUG] java.vendor.url.bug: https://github.com/adoptium/adoptium-support/issues
[DEBUG] java.vendor.version: Temurin-21.0.6+7
[DEBUG] java.version: 21.0.6
[DEBUG] java.version.date: 2025-01-21
[DEBUG] java.vm.compressedOopsMode: Zero based
[DEBUG] java.vm.info: mixed mode, sharing
[DEBUG] java.vm.name: OpenJDK 64-Bit Server VM
[DEBUG] java.vm.specification.name: Java Virtual Machine Specification
[DEBUG] java.vm.specification.vendor: Oracle Corporation
[DEBUG] java.vm.specification.version: 21
[DEBUG] java.vm.vendor: Eclipse Adoptium
[DEBUG] java.vm.version: 21.0.6+7-LTS
[DEBUG] javax-cache.version: 1.1.1
[DEBUG] javax-money.version: 1.1
[DEBUG] jaxen.version: 2.0.0
[DEBUG] jaybird.version: 6.0.3
[DEBUG] jboss-logging.version: 3.6.1.Final
[DEBUG] jdk.debug: release
[DEBUG] jdom2.version: 2.0.6.1
[DEBUG] jedis.version: 6.0.0
[DEBUG] jersey.version: 3.1.11
[DEBUG] jetty-reactive-httpclient.version: 4.0.13
[DEBUG] jetty.version: 12.0.31
[DEBUG] jmustache.version: 1.16
[DEBUG] jooq.version: 3.19.29
[DEBUG] json-path.version: 2.9.0
[DEBUG] json-smart.version: 2.5.2
[DEBUG] jsonassert.version: 1.5.3
[DEBUG] jtds.version: 1.3.1
[DEBUG] junit-jupiter.version: 5.12.2
[DEBUG] junit.version: 4.13.2
[DEBUG] kafka.version: 3.9.1
[DEBUG] kotlin-coroutines.version: 1.8.1
[DEBUG] kotlin-serialization.version: 1.6.3
[DEBUG] kotlin.version: 1.9.25
[DEBUG] lettuce.version: 6.6.0.RELEASE
[DEBUG] library.jansi.path: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476\lib\jansi-native
[DEBUG] line.separator:

[DEBUG] liquibase.version: 4.31.1
[DEBUG] log4j2.version: 2.24.3
[DEBUG] logback.version: 1.5.22
[DEBUG] lombok.version: 1.18.42
[DEBUG] mariadb.version: 3.5.7
[DEBUG] maven-antrun-plugin.version: 3.1.0
[DEBUG] maven-assembly-plugin.version: 3.7.1
[DEBUG] maven-clean-plugin.version: 3.4.1
[DEBUG] maven-compiler-plugin.version: 3.14.1
[DEBUG] maven-dependency-plugin.version: 3.8.1
[DEBUG] maven-deploy-plugin.version: 3.1.4
[DEBUG] maven-enforcer-plugin.version: 3.5.0
[DEBUG] maven-failsafe-plugin.version: 3.5.4
[DEBUG] maven-help-plugin.version: 3.5.1
[DEBUG] maven-install-plugin.version: 3.1.4
[DEBUG] maven-invoker-plugin.version: 3.9.1
[DEBUG] maven-jar-plugin.version: 3.4.2
[DEBUG] maven-javadoc-plugin.version: 3.11.3
[DEBUG] maven-resources-plugin.version: 3.3.1
[DEBUG] maven-shade-plugin.version: 3.6.1
[DEBUG] maven-source-plugin.version: 3.3.1
[DEBUG] maven-surefire-plugin.version: 3.5.4
[DEBUG] maven-war-plugin.version: 3.4.0
[DEBUG] maven.build.timestamp: 2026-09-21T17:53:14Z
[DEBUG] maven.build.version: Apache Maven 3.9.6 (bc0240f3c744dd6b6ec2920b3cd08dcc295161ae)
[DEBUG] maven.compiler.release: 21
[DEBUG] maven.conf: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476/conf
[DEBUG] maven.home: C:\Users\HP\.m2\wrapper\dists\apache-maven-3.9.6\0f95e7798d182e3371f3fee6d8202d3a56e6d71dfd3a2402139882ef2fbe7476
[DEBUG] maven.multiModuleProjectDirectory: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] maven.version: 3.9.6
[DEBUG] micrometer-tracing.version: 1.5.7
[DEBUG] micrometer.version: 1.15.7
[DEBUG] mockito.version: 5.17.0
[DEBUG] mongodb.version: 5.5.2
[DEBUG] mssql-jdbc.version: 12.10.2.jre11
[DEBUG] mysql.version: 9.5.0
[DEBUG] native-build-tools-plugin.version: 0.10.6
[DEBUG] native.encoding: Cp1252
[DEBUG] nekohtml.version: 1.9.22
[DEBUG] neo4j-java-driver.version: 5.28.10
[DEBUG] netty.version: 4.1.130.Final
[DEBUG] opentelemetry.version: 1.49.0
[DEBUG] oracle-database.version: 23.7.0.25.01
[DEBUG] oracle-r2dbc.version: 1.3.0
[DEBUG] os.arch: amd64
[DEBUG] os.name: Windows 11
[DEBUG] os.version: 10.0
[DEBUG] path.separator: ;
[DEBUG] pooled-jms.version: 3.1.8
[DEBUG] postgresql.version: 42.7.8
[DEBUG] project.baseUri: file:/C:/Users/HP/Documents/SpringBootPOSV2/backend/
[DEBUG] project.build.sourceEncoding: UTF-8
[DEBUG] project.reporting.outputEncoding: UTF-8
[DEBUG] prometheus-client.version: 1.3.10
[DEBUG] prometheus-simpleclient.version: 0.16.0
[DEBUG] pulsar-reactive.version: 0.6.0
[DEBUG] pulsar.version: 4.0.8
[DEBUG] quartz.version: 2.5.2
[DEBUG] querydsl.version: 5.1.0
[DEBUG] r2dbc-h2.version: 1.0.1.RELEASE
[DEBUG] r2dbc-mariadb.version: 1.3.0
[DEBUG] r2dbc-mssql.version: 1.0.3.RELEASE
[DEBUG] r2dbc-mysql.version: 1.4.1
[DEBUG] r2dbc-pool.version: 1.0.2.RELEASE
[DEBUG] r2dbc-postgresql.version: 1.0.9.RELEASE
[DEBUG] r2dbc-proxy.version: 1.1.6.RELEASE
[DEBUG] r2dbc-spi.version: 1.0.0.RELEASE
[DEBUG] rabbit-amqp-client.version: 5.25.0
[DEBUG] rabbit-stream-client.version: 0.23.0
[DEBUG] reactive-streams.version: 1.0.4
[DEBUG] reactor-bom.version: 2024.0.13
[DEBUG] resource.delimiter: @
[DEBUG] rest-assured.version: 5.5.6
[DEBUG] rsocket.version: 1.1.5
[DEBUG] rxjava3.version: 3.1.12
[DEBUG] saaj-impl.version: 3.0.4
[DEBUG] selenium-htmlunit.version: 4.30.0
[DEBUG] selenium.version: 4.31.0
[DEBUG] sendgrid.version: 4.10.3
[DEBUG] slf4j.version: 2.0.17
[DEBUG] snakeyaml.version: 2.4
[DEBUG] spring-amqp.version: 3.2.8
[DEBUG] spring-authorization-server.version: 1.5.5
[DEBUG] spring-batch.version: 5.2.4
[DEBUG] spring-boot.run.main-class: ${start-class}
[DEBUG] spring-data-bom.version: 2025.0.7
[DEBUG] spring-framework.version: 6.2.15
[DEBUG] spring-graphql.version: 1.4.4
[DEBUG] spring-hateoas.version: 2.5.1
[DEBUG] spring-integration.version: 6.5.5
[DEBUG] spring-kafka.version: 3.3.11
[DEBUG] spring-ldap.version: 3.3.5
[DEBUG] spring-pulsar.version: 1.2.13
[DEBUG] spring-restdocs.version: 3.0.5
[DEBUG] spring-retry.version: 2.0.12
[DEBUG] spring-security.version: 6.5.7
[DEBUG] spring-session.version: 3.5.4
[DEBUG] spring-ws.version: 4.1.2
[DEBUG] sqlite-jdbc.version: 3.49.1.0
[DEBUG] stderr.encoding: cp437
[DEBUG] stdout.encoding: cp437
[DEBUG] sun.arch.data.model: 64
[DEBUG] sun.boot.library.path: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin
[DEBUG] sun.cpu.endian: little
[DEBUG] sun.cpu.isalist: amd64
[DEBUG] sun.io.unicode.encoding: UnicodeLittle
[DEBUG] sun.java.command: org.codehaus.plexus.classworlds.launcher.Launcher clean test -X
[DEBUG] sun.java.launcher: SUN_STANDARD
[DEBUG] sun.jnu.encoding: Cp1252
[DEBUG] sun.management.compiler: HotSpot 64-Bit Tiered Compilers
[DEBUG] sun.os.patch.level:
[DEBUG] testcontainers-redis-module.version: 2.2.4
[DEBUG] testcontainers.version: 1.21.4
[DEBUG] thymeleaf-extras-data-attribute.version: 2.0.1
[DEBUG] thymeleaf-extras-springsecurity.version: 3.1.3.RELEASE
[DEBUG] thymeleaf-layout-dialect.version: 3.4.0
[DEBUG] thymeleaf.version: 3.1.3.RELEASE
[DEBUG] tomcat.version: 10.1.50
[DEBUG] unboundid-ldapsdk.version: 7.0.4
[DEBUG] undertow.version: 2.3.20.Final
[DEBUG] user.country: US
[DEBUG] user.dir: C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] user.home: C:\Users\HP
[DEBUG] user.language: en
[DEBUG] user.name: HP
[DEBUG] user.script:
[DEBUG] user.variant:
[DEBUG] versions-maven-plugin.version: 2.18.0
[DEBUG] vibur.version: 26.0
[DEBUG] webjars-locator-core.version: 0.59
[DEBUG] webjars-locator-lite.version: 1.1.2
[DEBUG] wsdl4j.version: 1.6.3
[DEBUG] xml-maven-plugin.version: 1.1.0
[DEBUG] xmlunit2.version: 2.10.4
[DEBUG] yasson.version: 3.0.4
[DEBUG] zipkin-reporter.version: 3.5.1
[DEBUG] Using 'UTF-8' encoding to copy filtered resources.
[DEBUG] Using 'UTF-8' encoding to copy filtered properties files.
[DEBUG] resource with targetPath null
directory C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\resources
excludes []
includes []
[DEBUG] ignoreDelta true
[INFO] Copying 1 resource from src\test\resources to target\test-classes
[DEBUG] Copying file application-test.properties
[DEBUG] file application-test.properties has a filtered file extension
[DEBUG] Using 'UTF-8' encoding to copy filtered resource 'application-test.properties'.
[DEBUG] copy C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\resources\application-test.properties to C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes\application-test.properties
[DEBUG] no user filter components
[INFO]
[INFO] --- compiler:3.13.0:testCompile (default-testCompile) @ billingsoftware ---
[DEBUG] Loading mojo org.apache.maven.plugins:maven-compiler-plugin:3.13.0:testCompile from plugin realm ClassRealm[plugin>org.apache.maven.plugins:maven-compiler-plugin:3.13.0, parent: jdk.internal.loader.ClassLoaders$AppClassLoader@33909752]
[DEBUG] Configuring mojo execution 'org.apache.maven.plugins:maven-compiler-plugin:3.13.0:testCompile:default-testCompile' with basic configurator -->
[DEBUG]   (s) groupId = org.projectlombok
[DEBUG]   (s) artifactId = lombok
[DEBUG]   (s) version = 1.18.36
[DEBUG]   (s) groupId = org.springframework.boot
[DEBUG]   (s) artifactId = spring-boot-configuration-processor
[DEBUG]   (s) version = 3.5.9
[DEBUG]   (f) annotationProcessorPaths = [org.projectlombok:lombok:1.18.36.jar, org.springframework.boot:spring-boot-configuration-processor:3.5.9.jar]
[DEBUG]   (f) annotationProcessorPathsUseDepMgmt = false
[DEBUG]   (f) basedir = C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG]   (f) buildDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target
[DEBUG]   (f) compileSourceRoots = [C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java]
[DEBUG]   (f) compilerId = javac
[DEBUG]   (f) createMissingPackageInfoClass = true
[DEBUG]   (f) debug = true
[DEBUG]   (f) debugFileName = javac-test
[DEBUG]   (f) enablePreview = false
[DEBUG]   (f) encoding = UTF-8
[DEBUG]   (f) failOnError = true
[DEBUG]   (f) failOnWarning = false
[DEBUG]   (f) fileExtensions = [jar, class]
[DEBUG]   (f) forceJavacCompilerUse = false
[DEBUG]   (f) forceLegacyJavacApi = false
[DEBUG]   (f) fork = false
[DEBUG]   (f) generatedTestSourcesDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-test-sources\test-annotations
[DEBUG]   (f) mojoExecution = org.apache.maven.plugins:maven-compiler-plugin:3.13.0:testCompile {execution: default-testCompile}
[DEBUG]   (f) optimize = false
[DEBUG]   (f) outputDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes
[DEBUG]   (f) parameters = true
[DEBUG]   (f) project = MavenProject: com.zirocraft:billingsoftware:0.0.1-SNAPSHOT @ C:\Users\HP\Documents\SpringBootPOSV2\backend\pom.xml
[DEBUG]   (s) release = 21
[DEBUG]   (f) session = org.apache.maven.execution.MavenSession@3791f50e
[DEBUG]   (f) showCompilationChanges = false
[DEBUG]   (f) showDeprecation = false
[DEBUG]   (f) showWarnings = true
[DEBUG]   (f) skipMultiThreadWarning = false
[DEBUG]   (f) source = 1.8
[DEBUG]   (f) staleMillis = 0
[DEBUG]   (s) target = 1.8
[DEBUG]   (f) testPath = [C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes, C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar, C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar, C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar, C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar, C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar, C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar, C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar, C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar, C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar, C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar, C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar, C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar, C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar, C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar, C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar, C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar, C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar, C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar, C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar, C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-devtools\3.5.9\spring-boot-devtools-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar, C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-test\3.5.9\spring-boot-starter-test-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test\3.5.9\spring-boot-test-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test-autoconfigure\3.5.9\spring-boot-test-autoconfigure-3.5.9.jar, C:\Users\HP\.m2\repository\com\jayway\jsonpath\json-path\2.9.0\json-path-2.9.0.jar, C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar, C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar, C:\Users\HP\.m2\repository\net\minidev\json-smart\2.5.2\json-smart-2.5.2.jar, C:\Users\HP\.m2\repository\net\minidev\accessors-smart\2.5.2\accessors-smart-2.5.2.jar, C:\Users\HP\.m2\repository\org\ow2\asm\asm\9.7.1\asm-9.7.1.jar, C:\Users\HP\.m2\repository\org\assertj\assertj-core\3.27.6\assertj-core-3.27.6.jar, C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy\1.17.8\byte-buddy-1.17.8.jar, C:\Users\HP\.m2\repository\org\awaitility\awaitility\4.2.2\awaitility-4.2.2.jar, C:\Users\HP\.m2\repository\org\hamcrest\hamcrest\3.0\hamcrest-3.0.jar, C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter\5.12.2\junit-jupiter-5.12.2.jar, C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.12.2\junit-jupiter-api-5.12.2.jar, C:\Users\HP\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar, C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-commons\1.12.2\junit-platform-commons-1.12.2.jar, C:\Users\HP\.m2\repository\org\apiguardian\apiguardian-api\1.1.2\apiguardian-api-1.1.2.jar, C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-params\5.12.2\junit-jupiter-params-5.12.2.jar, C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-engine\5.12.2\junit-jupiter-engine-5.12.2.jar, C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-engine\1.12.2\junit-platform-engine-1.12.2.jar, C:\Users\HP\.m2\repository\org\mockito\mockito-core\5.17.0\mockito-core-5.17.0.jar, C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar, C:\Users\HP\.m2\repository\org\objenesis\objenesis\3.3\objenesis-3.3.jar, C:\Users\HP\.m2\repository\org\mockito\mockito-junit-jupiter\5.17.0\mockito-junit-jupiter-5.17.0.jar, C:\Users\HP\.m2\repository\org\skyscreamer\jsonassert\1.5.3\jsonassert-1.5.3.jar, C:\Users\HP\.m2\repository\com\vaadin\external\google\android-json\0.0.20131108.vaadin1\android-json-0.0.20131108.vaadin1.jar, C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-test\6.2.15\spring-test-6.2.15.jar, C:\Users\HP\.m2\repository\org\xmlunit\xmlunit-core\2.10.4\xmlunit-core-2.10.4.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar, C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar, C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar, C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar, C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar, C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar, C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar, C:\Users\HP\.m2\repository\org\hibernate\common\hibernate-commons-annotations\7.0.3.Final\hibernate-commons-annotations-7.0.3.Final.jar, C:\Users\HP\.m2\repository\io\smallrye\jandex\3.2.0\jandex-3.2.0.jar, C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar, C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.6\jaxb-runtime-4.0.6.jar, C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.6\jaxb-core-4.0.6.jar, C:\Users\HP\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar, C:\Users\HP\.m2\repository\org\glassfish\jaxb\txw2\4.0.6\txw2-4.0.6.jar, C:\Users\HP\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar, C:\Users\HP\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar, C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar, C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar, C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar, C:\Users\HP\.m2\repository\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar, C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar, C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar, C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar, C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar, C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar, C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar, C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar, C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar, C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar, C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar, C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar, C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar, C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar, C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar, C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar, C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar, C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar, C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar, C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar, C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar, C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar, C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar, C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar, C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar, C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar, C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-testcontainers\3.5.9\spring-boot-testcontainers-3.5.9.jar, C:\Users\HP\.m2\repository\org\testcontainers\testcontainers\2.0.5\testcontainers-2.0.5.jar, C:\Users\HP\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar, C:\Users\HP\.m2\repository\commons-codec\commons-codec\1.18.0\commons-codec-1.18.0.jar, C:\Users\HP\.m2\repository\org\rnorth\duct-tape\duct-tape\1.0.8\duct-tape-1.0.8.jar, C:\Users\HP\.m2\repository\org\jetbrains\annotations\17.0.0\annotations-17.0.0.jar, C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-api\3.7.1\docker-java-api-3.7.1.jar, C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport-zerodep\3.7.1\docker-java-transport-zerodep-3.7.1.jar, C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport\3.7.1\docker-java-transport-3.7.1.jar, C:\Users\HP\.m2\repository\net\java\dev\jna\jna\5.18.1\jna-5.18.1.jar, C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-junit-jupiter\2.0.5\testcontainers-junit-jupiter-2.0.5.jar, C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-mysql\2.0.5\testcontainers-mysql-2.0.5.jar, C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-jdbc\2.0.5\testcontainers-jdbc-2.0.5.jar, C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-database-commons\2.0.5\testcontainers-database-commons-2.0.5.jar, C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar]
[DEBUG]   (f) useIncrementalCompilation = true
[DEBUG]   (f) useModulePath = true
[DEBUG]   (f) verbose = false
[DEBUG] -- end configuration --
[DEBUG] Using compiler 'javac'.
[DEBUG] Adding C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-test-sources\test-annotations to test-compile source roots:
C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java
[DEBUG] New test-compile source roots:
C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java
C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-test-sources\test-annotations
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=135000, ConflictMarker.markTime=87300, ConflictMarker.nodeCount=3, ConflictIdSorter.graphTime=116501, ConflictIdSorter.topsortTime=18900, ConflictIdSorter.conflictIdCount=2, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=144201, ConflictResolver.conflictItemCount=2, DfDependencyCollector.collectTime=695001, DfDependencyCollector.transformTime=532200}
[DEBUG] CompilerReuseStrategy: reuseCreated
[DEBUG] useIncrementalCompilation enabled
[INFO]  New dependency detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes\com\zirocraft\billingsoftware\BillingsoftwareApplication.class
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterInvocationTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterStateDiagnosticTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantIsolationHttpIntegrationTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterSessionLifecycleDiagnosticTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterRegistrationTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterAuthenticatedInvocationTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\UserRepositoryIntegrationTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\BillingsoftwareApplicationTests.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterChainDiagnosticTest.java
[INFO]  Stale source detected: C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\infrastructure\TestcontainersSmokeTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\BillingsoftwareApplicationTests.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\infrastructure\TestcontainersSmokeTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterAuthenticatedInvocationTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterChainDiagnosticTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterInvocationTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterRegistrationTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterSessionLifecycleDiagnosticTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantFilterStateDiagnosticTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\TenantIsolationHttpIntegrationTest.java
[INFO]  Input tree files (+): C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java\com\zirocraft\billingsoftware\UserRepositoryIntegrationTest.java
[INFO] Recompiling the module because of changed dependency.
[DEBUG] Classpath:
[DEBUG]  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes
[DEBUG]  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar
[DEBUG]  C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-devtools\3.5.9\spring-boot-devtools-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-test\3.5.9\spring-boot-starter-test-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test\3.5.9\spring-boot-test-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test-autoconfigure\3.5.9\spring-boot-test-autoconfigure-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\jayway\jsonpath\json-path\2.9.0\json-path-2.9.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\net\minidev\json-smart\2.5.2\json-smart-2.5.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\net\minidev\accessors-smart\2.5.2\accessors-smart-2.5.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\ow2\asm\asm\9.7.1\asm-9.7.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\assertj\assertj-core\3.27.6\assertj-core-3.27.6.jar
[DEBUG]  C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy\1.17.8\byte-buddy-1.17.8.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\awaitility\awaitility\4.2.2\awaitility-4.2.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\hamcrest\hamcrest\3.0\hamcrest-3.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter\5.12.2\junit-jupiter-5.12.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.12.2\junit-jupiter-api-5.12.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-commons\1.12.2\junit-platform-commons-1.12.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apiguardian\apiguardian-api\1.1.2\apiguardian-api-1.1.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-params\5.12.2\junit-jupiter-params-5.12.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-engine\5.12.2\junit-jupiter-engine-5.12.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-engine\1.12.2\junit-platform-engine-1.12.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\mockito\mockito-core\5.17.0\mockito-core-5.17.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\objenesis\objenesis\3.3\objenesis-3.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\mockito\mockito-junit-jupiter\5.17.0\mockito-junit-jupiter-5.17.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\skyscreamer\jsonassert\1.5.3\jsonassert-1.5.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\vaadin\external\google\android-json\0.0.20131108.vaadin1\android-json-0.0.20131108.vaadin1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-test\6.2.15\spring-test-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\xmlunit\xmlunit-core\2.10.4\xmlunit-core-2.10.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\hibernate\common\hibernate-commons-annotations\7.0.3.Final\hibernate-commons-annotations-7.0.3.Final.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\smallrye\jandex\3.2.0\jandex-3.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.6\jaxb-runtime-4.0.6.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.6\jaxb-core-4.0.6.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\glassfish\jaxb\txw2\4.0.6\txw2-4.0.6.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar
[DEBUG]  C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-testcontainers\3.5.9\spring-boot-testcontainers-3.5.9.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers\2.0.5\testcontainers-2.0.5.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\commons-codec\commons-codec\1.18.0\commons-codec-1.18.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\rnorth\duct-tape\duct-tape\1.0.8\duct-tape-1.0.8.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\jetbrains\annotations\17.0.0\annotations-17.0.0.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-api\3.7.1\docker-java-api-3.7.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport-zerodep\3.7.1\docker-java-transport-zerodep-3.7.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport\3.7.1\docker-java-transport-3.7.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\net\java\dev\jna\jna\5.18.1\jna-5.18.1.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-junit-jupiter\2.0.5\testcontainers-junit-jupiter-2.0.5.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-mysql\2.0.5\testcontainers-mysql-2.0.5.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-jdbc\2.0.5\testcontainers-jdbc-2.0.5.jar
[DEBUG]  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-database-commons\2.0.5\testcontainers-database-commons-2.0.5.jar
[DEBUG]  C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar
[DEBUG] Source roots:
[DEBUG]  C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java
[DEBUG]  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-test-sources\test-annotations
[DEBUG] Command line options:
[DEBUG] -d C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes -classpath C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes;C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar;C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar;C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar;C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar;C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar;C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar;C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar;C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar;C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar;C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar;C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar;C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar;C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar;C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar;C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar;C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar;C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar;C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar;C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar;C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-devtools\3.5.9\spring-boot-devtools-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar;C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-test\3.5.9\spring-boot-starter-test-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test\3.5.9\spring-boot-test-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test-autoconfigure\3.5.9\spring-boot-test-autoconfigure-3.5.9.jar;C:\Users\HP\.m2\repository\com\jayway\jsonpath\json-path\2.9.0\json-path-2.9.0.jar;C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar;C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar;C:\Users\HP\.m2\repository\net\minidev\json-smart\2.5.2\json-smart-2.5.2.jar;C:\Users\HP\.m2\repository\net\minidev\accessors-smart\2.5.2\accessors-smart-2.5.2.jar;C:\Users\HP\.m2\repository\org\ow2\asm\asm\9.7.1\asm-9.7.1.jar;C:\Users\HP\.m2\repository\org\assertj\assertj-core\3.27.6\assertj-core-3.27.6.jar;C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy\1.17.8\byte-buddy-1.17.8.jar;C:\Users\HP\.m2\repository\org\awaitility\awaitility\4.2.2\awaitility-4.2.2.jar;C:\Users\HP\.m2\repository\org\hamcrest\hamcrest\3.0\hamcrest-3.0.jar;C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter\5.12.2\junit-jupiter-5.12.2.jar;C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.12.2\junit-jupiter-api-5.12.2.jar;C:\Users\HP\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar;C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-commons\1.12.2\junit-platform-commons-1.12.2.jar;C:\Users\HP\.m2\repository\org\apiguardian\apiguardian-api\1.1.2\apiguardian-api-1.1.2.jar;C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-params\5.12.2\junit-jupiter-params-5.12.2.jar;C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-engine\5.12.2\junit-jupiter-engine-5.12.2.jar;C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-engine\1.12.2\junit-platform-engine-1.12.2.jar;C:\Users\HP\.m2\repository\org\mockito\mockito-core\5.17.0\mockito-core-5.17.0.jar;C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar;C:\Users\HP\.m2\repository\org\objenesis\objenesis\3.3\objenesis-3.3.jar;C:\Users\HP\.m2\repository\org\mockito\mockito-junit-jupiter\5.17.0\mockito-junit-jupiter-5.17.0.jar;C:\Users\HP\.m2\repository\org\skyscreamer\jsonassert\1.5.3\jsonassert-1.5.3.jar;C:\Users\HP\.m2\repository\com\vaadin\external\google\android-json\0.0.20131108.vaadin1\android-json-0.0.20131108.vaadin1.jar;C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-test\6.2.15\spring-test-6.2.15.jar;C:\Users\HP\.m2\repository\org\xmlunit\xmlunit-core\2.10.4\xmlunit-core-2.10.4.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar;C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar;C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar;C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar;C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar;C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar;C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar;C:\Users\HP\.m2\repository\org\hibernate\common\hibernate-commons-annotations\7.0.3.Final\hibernate-commons-annotations-7.0.3.Final.jar;C:\Users\HP\.m2\repository\io\smallrye\jandex\3.2.0\jandex-3.2.0.jar;C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar;C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.6\jaxb-runtime-4.0.6.jar;C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.6\jaxb-core-4.0.6.jar;C:\Users\HP\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar;C:\Users\HP\.m2\repository\org\glassfish\jaxb\txw2\4.0.6\txw2-4.0.6.jar;C:\Users\HP\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar;C:\Users\HP\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar;C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar;C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar;C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar;C:\Users\HP\.m2\repository\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar;C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar;C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar;C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar;C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar;C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar;C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar;C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar;C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar;C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar;C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar;C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar;C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar;C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar;C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar;C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar;C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar;C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar;C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar;C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar;C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar;C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar;C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar;C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar;C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar;C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-testcontainers\3.5.9\spring-boot-testcontainers-3.5.9.jar;C:\Users\HP\.m2\repository\org\testcontainers\testcontainers\2.0.5\testcontainers-2.0.5.jar;C:\Users\HP\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar;C:\Users\HP\.m2\repository\commons-codec\commons-codec\1.18.0\commons-codec-1.18.0.jar;C:\Users\HP\.m2\repository\org\rnorth\duct-tape\duct-tape\1.0.8\duct-tape-1.0.8.jar;C:\Users\HP\.m2\repository\org\jetbrains\annotations\17.0.0\annotations-17.0.0.jar;C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-api\3.7.1\docker-java-api-3.7.1.jar;C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport-zerodep\3.7.1\docker-java-transport-zerodep-3.7.1.jar;C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport\3.7.1\docker-java-transport-3.7.1.jar;C:\Users\HP\.m2\repository\net\java\dev\jna\jna\5.18.1\jna-5.18.1.jar;C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-junit-jupiter\2.0.5\testcontainers-junit-jupiter-2.0.5.jar;C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-mysql\2.0.5\testcontainers-mysql-2.0.5.jar;C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-jdbc\2.0.5\testcontainers-jdbc-2.0.5.jar;C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-database-commons\2.0.5\testcontainers-database-commons-2.0.5.jar;C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar; -sourcepath C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java;C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-test-sources\test-annotations; -s C:\Users\HP\Documents\SpringBootPOSV2\backend\target\generated-test-sources\test-annotations -processorpath C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar;C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-configuration-processor\3.5.9\spring-boot-configuration-processor-3.5.9.jar; -g -parameters --release 21 -encoding UTF-8 -XDuseUnsharedTable=true
[DEBUG] incrementalBuildHelper#beforeRebuildExecution
[INFO] Compiling 10 source files with javac [debug parameters release 21] to target\test-classes
[DEBUG] incrementalBuildHelper#afterRebuildExecution
[INFO] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/test/java/com/zirocraft/billingsoftware/BillingsoftwareApplicationTests.java: Some input files use or override a deprecated API.
[INFO] /C:/Users/HP/Documents/SpringBootPOSV2/backend/src/test/java/com/zirocraft/billingsoftware/BillingsoftwareApplicationTests.java: Recompile with -Xlint:deprecation for details.
[INFO]
[INFO] --- surefire:3.5.4:test (default-test) @ billingsoftware ---
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=132900, ConflictMarker.markTime=21600, ConflictMarker.nodeCount=25, ConflictIdSorter.graphTime=30900, ConflictIdSorter.topsortTime=21199, ConflictIdSorter.conflictIdCount=15, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=231500, ConflictResolver.conflictItemCount=25, DfDependencyCollector.collectTime=137350900, DfDependencyCollector.transformTime=465599}
[DEBUG] org.apache.maven.plugins:maven-surefire-plugin:jar:3.5.4
[DEBUG]    org.apache.maven.surefire:surefire-api:jar:3.5.4:compile
[DEBUG]       org.apache.maven.surefire:surefire-logger-api:jar:3.5.4:compile
[DEBUG]       org.apache.maven.surefire:surefire-shared-utils:jar:3.5.4:compile (version managed from default)
[DEBUG]    org.apache.maven.surefire:surefire-extensions-api:jar:3.5.4:compile
[DEBUG]    org.apache.maven.surefire:maven-surefire-common:jar:3.5.4:compile
[DEBUG]       org.apache.maven.surefire:surefire-booter:jar:3.5.4:compile
[DEBUG]          org.apache.maven.surefire:surefire-extensions-spi:jar:3.5.4:compile
[DEBUG]       org.apache.maven.resolver:maven-resolver-util:jar:1.4.1:compile
[DEBUG]          org.apache.maven.resolver:maven-resolver-api:jar:1.4.1:compile
[DEBUG]       org.apache.maven.shared:maven-common-artifact-filters:jar:3.4.0:compile (version managed from default)
[DEBUG]          org.slf4j:slf4j-api:jar:1.7.36:compile (version managed from default)
[DEBUG]       org.codehaus.plexus:plexus-java:jar:1.5.0:compile (version managed from default)
[DEBUG]          org.ow2.asm:asm:jar:9.8:compile
[DEBUG]          com.thoughtworks.qdox:qdox:jar:2.2.0:compile
[DEBUG] Created new class realm plugin>org.apache.maven.plugins:maven-surefire-plugin:3.5.4
[DEBUG] Importing foreign packages into class realm plugin>org.apache.maven.plugins:maven-surefire-plugin:3.5.4
[DEBUG]   Imported:  < maven.api
[DEBUG] Populating class realm plugin>org.apache.maven.plugins:maven-surefire-plugin:3.5.4
[DEBUG]   Included: org.apache.maven.plugins:maven-surefire-plugin:jar:3.5.4
[DEBUG]   Included: org.apache.maven.surefire:surefire-api:jar:3.5.4
[DEBUG]   Included: org.apache.maven.surefire:surefire-logger-api:jar:3.5.4
[DEBUG]   Included: org.apache.maven.surefire:surefire-shared-utils:jar:3.5.4
[DEBUG]   Included: org.apache.maven.surefire:surefire-extensions-api:jar:3.5.4
[DEBUG]   Included: org.apache.maven.surefire:maven-surefire-common:jar:3.5.4
[DEBUG]   Included: org.apache.maven.surefire:surefire-booter:jar:3.5.4
[DEBUG]   Included: org.apache.maven.surefire:surefire-extensions-spi:jar:3.5.4
[DEBUG]   Included: org.apache.maven.shared:maven-common-artifact-filters:jar:3.4.0
[DEBUG]   Included: org.codehaus.plexus:plexus-java:jar:1.5.0
[DEBUG]   Included: org.ow2.asm:asm:jar:9.8
[DEBUG]   Included: com.thoughtworks.qdox:qdox:jar:2.2.0
[DEBUG] Loading mojo org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test from plugin realm ClassRealm[plugin>org.apache.maven.plugins:maven-surefire-plugin:3.5.4, parent: jdk.internal.loader.ClassLoaders$AppClassLoader@33909752]
[DEBUG] Configuring mojo execution 'org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test:default-test' with basic configurator -->
[DEBUG]   (f) additionalClasspathDependencies = []
[DEBUG]   (s) additionalClasspathElements = []
[DEBUG]   (s) basedir = C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG]   (s) childDelegation = false
[DEBUG]   (f) classesDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes
[DEBUG]   (s) classpathDependencyExcludes = []
[DEBUG]   (s) dependenciesToScan = []
[DEBUG]   (s) enableAssertions = true
[DEBUG]   (s) enableOutErrElements = true
[DEBUG]   (s) enablePropertiesElement = true
[DEBUG]   (s) encoding = UTF-8
[DEBUG]   (s) excludeJUnit5Engines = []
[DEBUG]   (f) excludedEnvironmentVariables = []
[DEBUG]   (s) excludes = []
[DEBUG]   (s) failIfNoSpecifiedTests = true
[DEBUG]   (s) failIfNoTests = false
[DEBUG]   (s) failOnFlakeCount = 0
[DEBUG]   (f) forkCount = 1
[DEBUG]   (s) forkedProcessExitTimeoutInSeconds = 30
[DEBUG]   (s) includeJUnit5Engines = []
[DEBUG]   (s) includes = []
[DEBUG]   (s) junitArtifactName = junit:junit
[DEBUG]   (f) parallelMavenExecution = false
[DEBUG]   (s) parallelOptimized = true
[DEBUG]   (s) perCoreThreadCount = true
[DEBUG]   (s) pluginArtifactMap = {org.apache.maven.plugins:maven-surefire-plugin=org.apache.maven.plugins:maven-surefire-plugin:maven-plugin:3.5.4:, org.apache.maven.surefire:surefire-api=org.apache.maven.surefire:surefire-api:jar:3.5.4:compile, org.apache.maven.surefire:surefire-logger-api=org.apache.maven.surefire:surefire-logger-api:jar:3.5.4:compile, org.apache.maven.surefire:surefire-shared-utils=org.apache.maven.surefire:surefire-shared-utils:jar:3.5.4:compile, org.apache.maven.surefire:surefire-extensions-api=org.apache.maven.surefire:surefire-extensions-api:jar:3.5.4:compile, org.apache.maven.surefire:maven-surefire-common=org.apache.maven.surefire:maven-surefire-common:jar:3.5.4:compile, org.apache.maven.surefire:surefire-booter=org.apache.maven.surefire:surefire-booter:jar:3.5.4:compile, org.apache.maven.surefire:surefire-extensions-spi=org.apache.maven.surefire:surefire-extensions-spi:jar:3.5.4:compile, org.apache.maven.resolver:maven-resolver-util=org.apache.maven.resolver:maven-resolver-util:jar:1.4.1:compile, org.apache.maven.resolver:maven-resolver-api=org.apache.maven.resolver:maven-resolver-api:jar:1.4.1:compile, org.apache.maven.shared:maven-common-artifact-filters=org.apache.maven.shared:maven-common-artifact-filters:jar:3.4.0:compile, org.slf4j:slf4j-api=org.slf4j:slf4j-api:jar:1.7.36:compile, org.codehaus.plexus:plexus-java=org.codehaus.plexus:plexus-java:jar:1.5.0:compile, org.ow2.asm:asm=org.ow2.asm:asm:jar:9.8:compile, com.thoughtworks.qdox:qdox=com.thoughtworks.qdox:qdox:jar:2.2.0:compile}
[DEBUG]   (f) pluginDescriptor = Component Descriptor: role: 'org.apache.maven.plugin.Mojo', implementation: 'org.apache.maven.plugins.maven_surefire_plugin.HelpMojo', role hint: 'org.apache.maven.plugins:maven-surefire-plugin:3.5.4:help'
role: 'org.apache.maven.plugin.Mojo', implementation: 'org.apache.maven.plugin.surefire.SurefireMojo', role hint: 'org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test'
---
[DEBUG]   (s) printSummary = true
[DEBUG]   (s) project = MavenProject: com.zirocraft:billingsoftware:0.0.1-SNAPSHOT @ C:\Users\HP\Documents\SpringBootPOSV2\backend\pom.xml
[DEBUG]   (s) projectArtifactMap = {org.springframework.boot:spring-boot-starter-web=org.springframework.boot:spring-boot-starter-web:jar:3.5.9:compile, org.springframework.boot:spring-boot-starter=org.springframework.boot:spring-boot-starter:jar:3.5.9:compile, org.springframework.boot:spring-boot-starter-logging=org.springframework.boot:spring-boot-starter-logging:jar:3.5.9:compile, ch.qos.logback:logback-classic=ch.qos.logback:logback-classic:jar:1.5.22:compile, ch.qos.logback:logback-core=ch.qos.logback:logback-core:jar:1.5.22:compile, org.apache.logging.log4j:log4j-to-slf4j=org.apache.logging.log4j:log4j-to-slf4j:jar:2.24.3:compile, org.apache.logging.log4j:log4j-api=org.apache.logging.log4j:log4j-api:jar:2.24.3:compile, org.slf4j:jul-to-slf4j=org.slf4j:jul-to-slf4j:jar:2.0.17:compile, jakarta.annotation:jakarta.annotation-api=jakarta.annotation:jakarta.annotation-api:jar:2.1.1:compile, org.yaml:snakeyaml=org.yaml:snakeyaml:jar:2.4:compile, org.springframework.boot:spring-boot-starter-json=org.springframework.boot:spring-boot-starter-json:jar:3.5.9:compile, com.fasterxml.jackson.datatype:jackson-datatype-jdk8=com.fasterxml.jackson.datatype:jackson-datatype-jdk8:jar:2.19.4:compile, com.fasterxml.jackson.datatype:jackson-datatype-jsr310=com.fasterxml.jackson.datatype:jackson-datatype-jsr310:jar:2.19.4:compile, com.fasterxml.jackson.module:jackson-module-parameter-names=com.fasterxml.jackson.module:jackson-module-parameter-names:jar:2.19.4:compile, org.springframework.boot:spring-boot-starter-tomcat=org.springframework.boot:spring-boot-starter-tomcat:jar:3.5.9:compile, org.apache.tomcat.embed:tomcat-embed-core=org.apache.tomcat.embed:tomcat-embed-core:jar:10.1.50:compile, org.apache.tomcat.embed:tomcat-embed-websocket=org.apache.tomcat.embed:tomcat-embed-websocket:jar:10.1.50:compile, org.springframework:spring-web=org.springframework:spring-web:jar:6.2.15:compile, org.springframework:spring-beans=org.springframework:spring-beans:jar:6.2.15:compile, io.micrometer:micrometer-observation=io.micrometer:micrometer-observation:jar:1.15.7:compile, io.micrometer:micrometer-commons=io.micrometer:micrometer-commons:jar:1.15.7:compile, org.springframework:spring-webmvc=org.springframework:spring-webmvc:jar:6.2.15:compile, org.springframework:spring-context=org.springframework:spring-context:jar:6.2.15:compile, org.springframework:spring-expression=org.springframework:spring-expression:jar:6.2.15:compile, com.googlecode.owasp-java-html-sanitizer:owasp-java-html-sanitizer=com.googlecode.owasp-java-html-sanitizer:owasp-java-html-sanitizer:jar:20220608.1:compile, com.google.guava:guava=com.google.guava:guava:jar:30.1-jre:compile, com.google.guava:failureaccess=com.google.guava:failureaccess:jar:1.0.1:compile, com.google.guava:listenablefuture=com.google.guava:listenablefuture:jar:9999.0-empty-to-avoid-conflict-with-guava:compile, com.google.code.findbugs:jsr305=com.google.code.findbugs:jsr305:jar:3.0.2:compile, com.google.j2objc:j2objc-annotations=com.google.j2objc:j2objc-annotations:jar:1.3:compile, org.springframework.boot:spring-boot-devtools=org.springframework.boot:spring-boot-devtools:jar:3.5.9:runtime, org.springframework.boot:spring-boot=org.springframework.boot:spring-boot:jar:3.5.9:compile, org.springframework.boot:spring-boot-autoconfigure=org.springframework.boot:spring-boot-autoconfigure:jar:3.5.9:compile, org.projectlombok:lombok=org.projectlombok:lombok:jar:1.18.36:compile, org.springframework.boot:spring-boot-starter-test=org.springframework.boot:spring-boot-starter-test:jar:3.5.9:test, org.springframework.boot:spring-boot-test=org.springframework.boot:spring-boot-test:jar:3.5.9:test, org.springframework.boot:spring-boot-test-autoconfigure=org.springframework.boot:spring-boot-test-autoconfigure:jar:3.5.9:test, com.jayway.jsonpath:json-path=com.jayway.jsonpath:json-path:jar:2.9.0:test, jakarta.xml.bind:jakarta.xml.bind-api=jakarta.xml.bind:jakarta.xml.bind-api:jar:4.0.4:compile, jakarta.activation:jakarta.activation-api=jakarta.activation:jakarta.activation-api:jar:2.1.4:compile, net.minidev:json-smart=net.minidev:json-smart:jar:2.5.2:test, net.minidev:accessors-smart=net.minidev:accessors-smart:jar:2.5.2:test, org.ow2.asm:asm=org.ow2.asm:asm:jar:9.7.1:test, org.assertj:assertj-core=org.assertj:assertj-core:jar:3.27.6:test, net.bytebuddy:byte-buddy=net.bytebuddy:byte-buddy:jar:1.17.8:runtime, org.awaitility:awaitility=org.awaitility:awaitility:jar:4.2.2:test, org.hamcrest:hamcrest=org.hamcrest:hamcrest:jar:3.0:test, org.junit.jupiter:junit-jupiter=org.junit.jupiter:junit-jupiter:jar:5.12.2:test, org.junit.jupiter:junit-jupiter-api=org.junit.jupiter:junit-jupiter-api:jar:5.12.2:test, org.opentest4j:opentest4j=org.opentest4j:opentest4j:jar:1.3.0:test, org.junit.platform:junit-platform-commons=org.junit.platform:junit-platform-commons:jar:1.12.2:test, org.apiguardian:apiguardian-api=org.apiguardian:apiguardian-api:jar:1.1.2:test, org.junit.jupiter:junit-jupiter-params=org.junit.jupiter:junit-jupiter-params:jar:5.12.2:test, org.junit.jupiter:junit-jupiter-engine=org.junit.jupiter:junit-jupiter-engine:jar:5.12.2:test, org.junit.platform:junit-platform-engine=org.junit.platform:junit-platform-engine:jar:1.12.2:test, org.mockito:mockito-core=org.mockito:mockito-core:jar:5.17.0:test, net.bytebuddy:byte-buddy-agent=net.bytebuddy:byte-buddy-agent:jar:1.17.8:test, org.objenesis:objenesis=org.objenesis:objenesis:jar:3.3:test, org.mockito:mockito-junit-jupiter=org.mockito:mockito-junit-jupiter:jar:5.17.0:test, org.skyscreamer:jsonassert=org.skyscreamer:jsonassert:jar:1.5.3:test, com.vaadin.external.google:android-json=com.vaadin.external.google:android-json:jar:0.0.20131108.vaadin1:test, org.springframework:spring-core=org.springframework:spring-core:jar:6.2.15:compile, org.springframework:spring-jcl=org.springframework:spring-jcl:jar:6.2.15:compile, org.springframework:spring-test=org.springframework:spring-test:jar:6.2.15:test, org.xmlunit:xmlunit-core=org.xmlunit:xmlunit-core:jar:2.10.4:test, org.springframework.boot:spring-boot-starter-data-jpa=org.springframework.boot:spring-boot-starter-data-jpa:jar:3.5.9:compile, org.springframework.boot:spring-boot-starter-jdbc=org.springframework.boot:spring-boot-starter-jdbc:jar:3.5.9:compile, com.zaxxer:HikariCP=com.zaxxer:HikariCP:jar:6.3.3:compile, org.springframework:spring-jdbc=org.springframework:spring-jdbc:jar:6.2.15:compile, org.hibernate.orm:hibernate-core=org.hibernate.orm:hibernate-core:jar:6.6.39.Final:compile, jakarta.persistence:jakarta.persistence-api=jakarta.persistence:jakarta.persistence-api:jar:3.1.0:compile, jakarta.transaction:jakarta.transaction-api=jakarta.transaction:jakarta.transaction-api:jar:2.0.1:compile, org.jboss.logging:jboss-logging=org.jboss.logging:jboss-logging:jar:3.6.1.Final:compile, org.hibernate.common:hibernate-commons-annotations=org.hibernate.common:hibernate-commons-annotations:jar:7.0.3.Final:runtime, io.smallrye:jandex=io.smallrye:jandex:jar:3.2.0:runtime, com.fasterxml:classmate=com.fasterxml:classmate:jar:1.7.1:compile, org.glassfish.jaxb:jaxb-runtime=org.glassfish.jaxb:jaxb-runtime:jar:4.0.6:runtime, org.glassfish.jaxb:jaxb-core=org.glassfish.jaxb:jaxb-core:jar:4.0.6:runtime, org.eclipse.angus:angus-activation=org.eclipse.angus:angus-activation:jar:2.0.3:runtime, org.glassfish.jaxb:txw2=org.glassfish.jaxb:txw2:jar:4.0.6:runtime, com.sun.istack:istack-commons-runtime=com.sun.istack:istack-commons-runtime:jar:4.1.2:runtime, jakarta.inject:jakarta.inject-api=jakarta.inject:jakarta.inject-api:jar:2.0.1:runtime, org.antlr:antlr4-runtime=org.antlr:antlr4-runtime:jar:4.13.0:compile, org.springframework.data:spring-data-jpa=org.springframework.data:spring-data-jpa:jar:3.5.7:compile, org.springframework.data:spring-data-commons=org.springframework.data:spring-data-commons:jar:3.5.7:compile, org.springframework:spring-orm=org.springframework:spring-orm:jar:6.2.15:compile, org.springframework:spring-tx=org.springframework:spring-tx:jar:6.2.15:compile, org.springframework:spring-aspects=org.springframework:spring-aspects:jar:6.2.15:compile, org.aspectj:aspectjweaver=org.aspectj:aspectjweaver:jar:1.9.25.1:compile, com.mysql:mysql-connector-j=com.mysql:mysql-connector-j:jar:9.5.0:runtime, org.springframework.boot:spring-boot-starter-security=org.springframework.boot:spring-boot-starter-security:jar:3.5.9:compile, org.springframework:spring-aop=org.springframework:spring-aop:jar:6.2.15:compile, org.springframework.security:spring-security-config=org.springframework.security:spring-security-config:jar:6.5.7:compile, org.springframework.security:spring-security-core=org.springframework.security:spring-security-core:jar:6.5.7:compile, org.springframework.security:spring-security-crypto=org.springframework.security:spring-security-crypto:jar:6.5.7:compile, org.springframework.security:spring-security-web=org.springframework.security:spring-security-web:jar:6.5.7:compile, io.jsonwebtoken:jjwt=io.jsonwebtoken:jjwt:jar:0.9.1:compile, com.fasterxml.jackson.core:jackson-databind=com.fasterxml.jackson.core:jackson-databind:jar:2.19.4:compile, com.fasterxml.jackson.core:jackson-annotations=com.fasterxml.jackson.core:jackson-annotations:jar:2.19.4:compile, com.fasterxml.jackson.core:jackson-core=com.fasterxml.jackson.core:jackson-core:jar:2.19.4:compile, javax.xml.bind:jaxb-api=javax.xml.bind:jaxb-api:jar:2.3.1:compile, javax.activation:javax.activation-api=javax.activation:javax.activation-api:jar:1.2.0:compile, io.github.cdimascio:dotenv-java=io.github.cdimascio:dotenv-java:jar:3.0.0:compile, org.apache.tika:tika-core=org.apache.tika:tika-core:jar:2.9.2:compile, org.slf4j:slf4j-api=org.slf4j:slf4j-api:jar:2.0.17:compile, com.bucket4j:bucket4j-core=com.bucket4j:bucket4j-core:jar:8.10.1:compile, org.springframework.boot:spring-boot-starter-validation=org.springframework.boot:spring-boot-starter-validation:jar:3.5.9:compile, org.apache.tomcat.embed:tomcat-embed-el=org.apache.tomcat.embed:tomcat-embed-el:jar:10.1.50:compile, org.hibernate.validator:hibernate-validator=org.hibernate.validator:hibernate-validator:jar:8.0.3.Final:compile, jakarta.validation:jakarta.validation-api=jakarta.validation:jakarta.validation-api:jar:3.0.2:compile, com.github.ben-manes.caffeine:caffeine=com.github.ben-manes.caffeine:caffeine:jar:3.1.8:compile, org.checkerframework:checker-qual=org.checkerframework:checker-qual:jar:3.37.0:compile, com.google.errorprone:error_prone_annotations=com.google.errorprone:error_prone_annotations:jar:2.21.1:compile, org.springframework.boot:spring-boot-starter-websocket=org.springframework.boot:spring-boot-starter-websocket:jar:3.5.9:compile, org.springframework:spring-messaging=org.springframework:spring-messaging:jar:6.2.15:compile, org.springframework:spring-websocket=org.springframework:spring-websocket:jar:6.2.15:compile, org.springdoc:springdoc-openapi-starter-webmvc-ui=org.springdoc:springdoc-openapi-starter-webmvc-ui:jar:2.2.0:compile, org.webjars:swagger-ui=org.webjars:swagger-ui:jar:5.2.0:compile, org.springdoc:springdoc-openapi-starter-webmvc-api=org.springdoc:springdoc-openapi-starter-webmvc-api:jar:2.2.0:compile, org.springdoc:springdoc-openapi-starter-common=org.springdoc:springdoc-openapi-starter-common:jar:2.2.0:compile, io.swagger.core.v3:swagger-core-jakarta=io.swagger.core.v3:swagger-core-jakarta:jar:2.2.15:compile, org.apache.commons:commons-lang3=org.apache.commons:commons-lang3:jar:3.17.0:compile, io.swagger.core.v3:swagger-annotations-jakarta=io.swagger.core.v3:swagger-annotations-jakarta:jar:2.2.15:compile, io.swagger.core.v3:swagger-models-jakarta=io.swagger.core.v3:swagger-models-jakarta:jar:2.2.15:compile, com.fasterxml.jackson.dataformat:jackson-dataformat-yaml=com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:jar:2.19.4:compile, org.springframework.boot:spring-boot-testcontainers=org.springframework.boot:spring-boot-testcontainers:jar:3.5.9:test, org.testcontainers:testcontainers=org.testcontainers:testcontainers:jar:2.0.5:test, org.apache.commons:commons-compress=org.apache.commons:commons-compress:jar:1.28.0:test, commons-codec:commons-codec=commons-codec:commons-codec:jar:1.18.0:test, org.rnorth.duct-tape:duct-tape=org.rnorth.duct-tape:duct-tape:jar:1.0.8:test, org.jetbrains:annotations=org.jetbrains:annotations:jar:17.0.0:test, com.github.docker-java:docker-java-api=com.github.docker-java:docker-java-api:jar:3.7.1:test, com.github.docker-java:docker-java-transport-zerodep=com.github.docker-java:docker-java-transport-zerodep:jar:3.7.1:test, com.github.docker-java:docker-java-transport=com.github.docker-java:docker-java-transport:jar:3.7.1:test, net.java.dev.jna:jna=net.java.dev.jna:jna:jar:5.18.1:test, org.testcontainers:testcontainers-junit-jupiter=org.testcontainers:testcontainers-junit-jupiter:jar:2.0.5:test, org.testcontainers:testcontainers-mysql=org.testcontainers:testcontainers-mysql:jar:2.0.5:test, org.testcontainers:testcontainers-jdbc=org.testcontainers:testcontainers-jdbc:jar:2.0.5:test, org.testcontainers:testcontainers-database-commons=org.testcontainers:testcontainers-database-commons:jar:2.0.5:test, commons-io:commons-io=commons-io:commons-io:jar:2.20.0:compile}
[DEBUG]   (s) projectBuildDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target
[DEBUG]   (f) promoteUserPropertiesToSystemProperties = true
[DEBUG]   (s) redirectTestOutputToFile = false
[DEBUG]   (s) reportFormat = brief
[DEBUG]   (s) reportsDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\surefire-reports
[DEBUG]   (f) rerunFailingTestsCount = 0
[DEBUG]   (f) reuseForks = true
[DEBUG]   (s) runOrder = filesystem
[DEBUG]   (s) session = org.apache.maven.execution.MavenSession@3791f50e
[DEBUG]   (f) shutdown = exit
[DEBUG]   (s) skip = false
[DEBUG]   (f) skipAfterFailureCount = 0
[DEBUG]   (s) skipTests = false
[DEBUG]   (s) suiteXmlFiles = []
[DEBUG]   (s) tempDir = surefire
[DEBUG]   (s) testClassesDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes
[DEBUG]   (s) testFailureIgnore = false
[DEBUG]   (s) testNGArtifactName = org.testng:testng
[DEBUG]   (s) testSourceDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend\src\test\java
[DEBUG]   (s) threadCountClasses = 0
[DEBUG]   (s) threadCountMethods = 0
[DEBUG]   (s) threadCountSuites = 0
[DEBUG]   (s) trimStackTrace = false
[DEBUG]   (s) useFile = true
[DEBUG]   (s) useManifestOnlyJar = true
[DEBUG]   (f) useModulePath = true
[DEBUG]   (s) useSystemClassLoader = true
[DEBUG]   (s) useUnlimitedThreads = false
[DEBUG]   (s) workingDirectory = C:\Users\HP\Documents\SpringBootPOSV2\backend
[DEBUG] -- end configuration --
[DEBUG] Using JVM: C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin\java with Java version 21.0
[DEBUG] Resolved included and excluded patterns: **/Test*.java, **/*Test.java, **/*Tests.java, **/*TestCase.java, !**/*$*
[DEBUG] Surefire report directory: C:\Users\HP\Documents\SpringBootPOSV2\backend\target\surefire-reports
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[DEBUG] Using the provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[DEBUG] Setting system property [basedir]=[C:\Users\HP\Documents\SpringBootPOSV2\backend]
[DEBUG] Setting system property [localRepository]=[C:\Users\HP\.m2\repository]
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=16299, ConflictMarker.markTime=11700, ConflictMarker.nodeCount=9, ConflictIdSorter.graphTime=22600, ConflictIdSorter.topsortTime=11800, ConflictIdSorter.conflictIdCount=5, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=87201, ConflictResolver.conflictItemCount=8, DfDependencyCollector.collectTime=6800200, DfDependencyCollector.transformTime=166700}
[DEBUG] Found implementation of fork node factory: org.apache.maven.plugin.surefire.extensions.LegacyForkNodeFactory
[DEBUG] Using fork starter with configuration implementation org.apache.maven.plugin.surefire.booterclient.JarManifestForkConfiguration
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=23200, ConflictMarker.markTime=16300, ConflictMarker.nodeCount=17, ConflictIdSorter.graphTime=66599, ConflictIdSorter.topsortTime=14901, ConflictIdSorter.conflictIdCount=10, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=128101, ConflictResolver.conflictItemCount=16, DfDependencyCollector.collectTime=35683700, DfDependencyCollector.transformTime=269100}
[DEBUG] Resolving artifact org.junit.platform:junit-platform-launcher:1.12.2
[DEBUG] Dependency collection stats {ConflictMarker.analyzeTime=30100, ConflictMarker.markTime=18500, ConflictMarker.nodeCount=8, ConflictIdSorter.graphTime=11600, ConflictIdSorter.topsortTime=17399, ConflictIdSorter.conflictIdCount=5, ConflictIdSorter.conflictIdCycleCount=0, ConflictResolver.totalTime=144700, ConflictResolver.conflictItemCount=7, DfDependencyCollector.collectTime=7315100, DfDependencyCollector.transformTime=250399}
[DEBUG] Resolved artifact org.junit.platform:junit-platform-launcher:1.12.2 to [org.junit.platform:junit-platform-launcher:jar:1.12.2, org.junit.platform:junit-platform-engine:jar:1.12.2, org.opentest4j:opentest4j:jar:1.3.0, org.junit.platform:junit-platform-commons:jar:1.12.2, org.apiguardian:apiguardian-api:jar:1.1.2]
[DEBUG] test classpath:  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar  C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar  C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar  C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar  C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar  C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar  C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar  C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar  C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar  C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar  C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar  C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar  C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar  C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar  C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar  C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-devtools\3.5.9\spring-boot-devtools-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar  C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-test\3.5.9\spring-boot-starter-test-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test\3.5.9\spring-boot-test-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test-autoconfigure\3.5.9\spring-boot-test-autoconfigure-3.5.9.jar  C:\Users\HP\.m2\repository\com\jayway\jsonpath\json-path\2.9.0\json-path-2.9.0.jar  C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar  C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar  C:\Users\HP\.m2\repository\net\minidev\json-smart\2.5.2\json-smart-2.5.2.jar  C:\Users\HP\.m2\repository\net\minidev\accessors-smart\2.5.2\accessors-smart-2.5.2.jar  C:\Users\HP\.m2\repository\org\ow2\asm\asm\9.7.1\asm-9.7.1.jar  C:\Users\HP\.m2\repository\org\assertj\assertj-core\3.27.6\assertj-core-3.27.6.jar  C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy\1.17.8\byte-buddy-1.17.8.jar  C:\Users\HP\.m2\repository\org\awaitility\awaitility\4.2.2\awaitility-4.2.2.jar  C:\Users\HP\.m2\repository\org\hamcrest\hamcrest\3.0\hamcrest-3.0.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter\5.12.2\junit-jupiter-5.12.2.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.12.2\junit-jupiter-api-5.12.2.jar  C:\Users\HP\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-commons\1.12.2\junit-platform-commons-1.12.2.jar  C:\Users\HP\.m2\repository\org\apiguardian\apiguardian-api\1.1.2\apiguardian-api-1.1.2.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-params\5.12.2\junit-jupiter-params-5.12.2.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-engine\5.12.2\junit-jupiter-engine-5.12.2.jar  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-engine\1.12.2\junit-platform-engine-1.12.2.jar  C:\Users\HP\.m2\repository\org\mockito\mockito-core\5.17.0\mockito-core-5.17.0.jar  C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar  C:\Users\HP\.m2\repository\org\objenesis\objenesis\3.3\objenesis-3.3.jar  C:\Users\HP\.m2\repository\org\mockito\mockito-junit-jupiter\5.17.0\mockito-junit-jupiter-5.17.0.jar  C:\Users\HP\.m2\repository\org\skyscreamer\jsonassert\1.5.3\jsonassert-1.5.3.jar  C:\Users\HP\.m2\repository\com\vaadin\external\google\android-json\0.0.20131108.vaadin1\android-json-0.0.20131108.vaadin1.jar  C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-test\6.2.15\spring-test-6.2.15.jar  C:\Users\HP\.m2\repository\org\xmlunit\xmlunit-core\2.10.4\xmlunit-core-2.10.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar  C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar  C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar  C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar  C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar  C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar  C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar  C:\Users\HP\.m2\repository\org\hibernate\common\hibernate-commons-annotations\7.0.3.Final\hibernate-commons-annotations-7.0.3.Final.jar  C:\Users\HP\.m2\repository\io\smallrye\jandex\3.2.0\jandex-3.2.0.jar  C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar  C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.6\jaxb-runtime-4.0.6.jar  C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.6\jaxb-core-4.0.6.jar  C:\Users\HP\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar  C:\Users\HP\.m2\repository\org\glassfish\jaxb\txw2\4.0.6\txw2-4.0.6.jar  C:\Users\HP\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar  C:\Users\HP\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar  C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar  C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar  C:\Users\HP\.m2\repository\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar  C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar  C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar  C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar  C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar  C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar  C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar  C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar  C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar  C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar  C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar  C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar  C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar  C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar  C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-testcontainers\3.5.9\spring-boot-testcontainers-3.5.9.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers\2.0.5\testcontainers-2.0.5.jar  C:\Users\HP\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar  C:\Users\HP\.m2\repository\commons-codec\commons-codec\1.18.0\commons-codec-1.18.0.jar  C:\Users\HP\.m2\repository\org\rnorth\duct-tape\duct-tape\1.0.8\duct-tape-1.0.8.jar  C:\Users\HP\.m2\repository\org\jetbrains\annotations\17.0.0\annotations-17.0.0.jar  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-api\3.7.1\docker-java-api-3.7.1.jar  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport-zerodep\3.7.1\docker-java-transport-zerodep-3.7.1.jar  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport\3.7.1\docker-java-transport-3.7.1.jar  C:\Users\HP\.m2\repository\net\java\dev\jna\jna\5.18.1\jna-5.18.1.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-junit-jupiter\2.0.5\testcontainers-junit-jupiter-2.0.5.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-mysql\2.0.5\testcontainers-mysql-2.0.5.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-jdbc\2.0.5\testcontainers-jdbc-2.0.5.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-database-commons\2.0.5\testcontainers-database-commons-2.0.5.jar  C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar
[DEBUG] provider classpath:  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-junit-platform\3.5.4\surefire-junit-platform-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-api\3.5.4\surefire-api-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-logger-api\3.5.4\surefire-logger-api-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-shared-utils\3.5.4\surefire-shared-utils-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\common-java5\3.5.4\common-java5-3.5.4.jar  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-launcher\1.12.2\junit-platform-launcher-1.12.2.jar
[DEBUG] test(compact) classpath:  test-classes  classes  spring-boot-starter-web-3.5.9.jar  spring-boot-starter-3.5.9.jar  spring-boot-starter-logging-3.5.9.jar  logback-classic-1.5.22.jar  logback-core-1.5.22.jar  log4j-to-slf4j-2.24.3.jar  log4j-api-2.24.3.jar  jul-to-slf4j-2.0.17.jar  jakarta.annotation-api-2.1.1.jar  snakeyaml-2.4.jar  spring-boot-starter-json-3.5.9.jar  jackson-datatype-jdk8-2.19.4.jar  jackson-datatype-jsr310-2.19.4.jar  jackson-module-parameter-names-2.19.4.jar  spring-boot-starter-tomcat-3.5.9.jar  tomcat-embed-core-10.1.50.jar  tomcat-embed-websocket-10.1.50.jar  spring-web-6.2.15.jar  spring-beans-6.2.15.jar  micrometer-observation-1.15.7.jar  micrometer-commons-1.15.7.jar  spring-webmvc-6.2.15.jar  spring-context-6.2.15.jar  spring-expression-6.2.15.jar  owasp-java-html-sanitizer-20220608.1.jar  guava-30.1-jre.jar  failureaccess-1.0.1.jar  listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar  jsr305-3.0.2.jar  j2objc-annotations-1.3.jar  spring-boot-devtools-3.5.9.jar  spring-boot-3.5.9.jar  spring-boot-autoconfigure-3.5.9.jar  lombok-1.18.36.jar  spring-boot-starter-test-3.5.9.jar  spring-boot-test-3.5.9.jar  spring-boot-test-autoconfigure-3.5.9.jar  json-path-2.9.0.jar  jakarta.xml.bind-api-4.0.4.jar  jakarta.activation-api-2.1.4.jar  json-smart-2.5.2.jar  accessors-smart-2.5.2.jar  asm-9.7.1.jar  assertj-core-3.27.6.jar  byte-buddy-1.17.8.jar  awaitility-4.2.2.jar  hamcrest-3.0.jar  junit-jupiter-5.12.2.jar  junit-jupiter-api-5.12.2.jar  opentest4j-1.3.0.jar  junit-platform-commons-1.12.2.jar  apiguardian-api-1.1.2.jar  junit-jupiter-params-5.12.2.jar  junit-jupiter-engine-5.12.2.jar  junit-platform-engine-1.12.2.jar  mockito-core-5.17.0.jar  byte-buddy-agent-1.17.8.jar  objenesis-3.3.jar  mockito-junit-jupiter-5.17.0.jar  jsonassert-1.5.3.jar  android-json-0.0.20131108.vaadin1.jar  spring-core-6.2.15.jar  spring-jcl-6.2.15.jar  spring-test-6.2.15.jar  xmlunit-core-2.10.4.jar  spring-boot-starter-data-jpa-3.5.9.jar  spring-boot-starter-jdbc-3.5.9.jar  HikariCP-6.3.3.jar  spring-jdbc-6.2.15.jar  hibernate-core-6.6.39.Final.jar  jakarta.persistence-api-3.1.0.jar  jakarta.transaction-api-2.0.1.jar  jboss-logging-3.6.1.Final.jar  hibernate-commons-annotations-7.0.3.Final.jar  jandex-3.2.0.jar  classmate-1.7.1.jar  jaxb-runtime-4.0.6.jar  jaxb-core-4.0.6.jar  angus-activation-2.0.3.jar  txw2-4.0.6.jar  istack-commons-runtime-4.1.2.jar  jakarta.inject-api-2.0.1.jar  antlr4-runtime-4.13.0.jar  spring-data-jpa-3.5.7.jar  spring-data-commons-3.5.7.jar  spring-orm-6.2.15.jar  spring-tx-6.2.15.jar  spring-aspects-6.2.15.jar  aspectjweaver-1.9.25.1.jar  mysql-connector-j-9.5.0.jar  spring-boot-starter-security-3.5.9.jar  spring-aop-6.2.15.jar  spring-security-config-6.5.7.jar  spring-security-core-6.5.7.jar  spring-security-crypto-6.5.7.jar  spring-security-web-6.5.7.jar  jjwt-0.9.1.jar  jackson-databind-2.19.4.jar  jackson-annotations-2.19.4.jar  jackson-core-2.19.4.jar  jaxb-api-2.3.1.jar  javax.activation-api-1.2.0.jar  dotenv-java-3.0.0.jar  tika-core-2.9.2.jar  slf4j-api-2.0.17.jar  bucket4j-core-8.10.1.jar  spring-boot-starter-validation-3.5.9.jar  tomcat-embed-el-10.1.50.jar  hibernate-validator-8.0.3.Final.jar  jakarta.validation-api-3.0.2.jar  caffeine-3.1.8.jar  checker-qual-3.37.0.jar  error_prone_annotations-2.21.1.jar  spring-boot-starter-websocket-3.5.9.jar  spring-messaging-6.2.15.jar  spring-websocket-6.2.15.jar  springdoc-openapi-starter-webmvc-ui-2.2.0.jar  swagger-ui-5.2.0.jar  springdoc-openapi-starter-webmvc-api-2.2.0.jar  springdoc-openapi-starter-common-2.2.0.jar  swagger-core-jakarta-2.2.15.jar  commons-lang3-3.17.0.jar  swagger-annotations-jakarta-2.2.15.jar  swagger-models-jakarta-2.2.15.jar  jackson-dataformat-yaml-2.19.4.jar  spring-boot-testcontainers-3.5.9.jar  testcontainers-2.0.5.jar  commons-compress-1.28.0.jar  commons-codec-1.18.0.jar  duct-tape-1.0.8.jar  annotations-17.0.0.jar  docker-java-api-3.7.1.jar  docker-java-transport-zerodep-3.7.1.jar  docker-java-transport-3.7.1.jar  jna-5.18.1.jar  testcontainers-junit-jupiter-2.0.5.jar  testcontainers-mysql-2.0.5.jar  testcontainers-jdbc-2.0.5.jar  testcontainers-database-commons-2.0.5.jar  commons-io-2.20.0.jar
[DEBUG] provider(compact) classpath:  surefire-junit-platform-3.5.4.jar  surefire-api-3.5.4.jar  surefire-logger-api-3.5.4.jar  surefire-shared-utils-3.5.4.jar  common-java5-3.5.4.jar  junit-platform-launcher-1.12.2.jar
[DEBUG] in-process classpath:  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-junit-platform\3.5.4\surefire-junit-platform-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-api\3.5.4\surefire-api-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-logger-api\3.5.4\surefire-logger-api-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-shared-utils\3.5.4\surefire-shared-utils-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\common-java5\3.5.4\common-java5-3.5.4.jar  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-launcher\1.12.2\junit-platform-launcher-1.12.2.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\maven-surefire-common\3.5.4\maven-surefire-common-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-booter\3.5.4\surefire-booter-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-extensions-api\3.5.4\surefire-extensions-api-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-extensions-spi\3.5.4\surefire-extensions-spi-3.5.4.jar
[DEBUG] in-process(compact) classpath:  surefire-junit-platform-3.5.4.jar  surefire-api-3.5.4.jar  surefire-logger-api-3.5.4.jar  surefire-shared-utils-3.5.4.jar  common-java5-3.5.4.jar  junit-platform-launcher-1.12.2.jar  maven-surefire-common-3.5.4.jar  surefire-booter-3.5.4.jar  surefire-extensions-api-3.5.4.jar  surefire-extensions-spi-3.5.4.jar
[INFO]
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[DEBUG] Determined Maven Process ID 16988
[DEBUG] Fork Channel [1] connection string 'pipe://1' for the implementation class org.apache.maven.plugin.surefire.extensions.LegacyForkChannel
[DEBUG] boot classpath:  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-booter\3.5.4\surefire-booter-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-api\3.5.4\surefire-api-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-extensions-spi\3.5.4\surefire-extensions-spi-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-shared-utils\3.5.4\surefire-shared-utils-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-logger-api\3.5.4\surefire-logger-api-3.5.4.jar  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\test-classes  C:\Users\HP\Documents\SpringBootPOSV2\backend\target\classes  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-web\3.5.9\spring-boot-starter-web-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter\3.5.9\spring-boot-starter-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-logging\3.5.9\spring-boot-starter-logging-3.5.9.jar  C:\Users\HP\.m2\repository\ch\qos\logback\logback-classic\1.5.22\logback-classic-1.5.22.jar  C:\Users\HP\.m2\repository\ch\qos\logback\logback-core\1.5.22\logback-core-1.5.22.jar  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-to-slf4j\2.24.3\log4j-to-slf4j-2.24.3.jar  C:\Users\HP\.m2\repository\org\apache\logging\log4j\log4j-api\2.24.3\log4j-api-2.24.3.jar  C:\Users\HP\.m2\repository\org\slf4j\jul-to-slf4j\2.0.17\jul-to-slf4j-2.0.17.jar  C:\Users\HP\.m2\repository\jakarta\annotation\jakarta.annotation-api\2.1.1\jakarta.annotation-api-2.1.1.jar  C:\Users\HP\.m2\repository\org\yaml\snakeyaml\2.4\snakeyaml-2.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-json\3.5.9\spring-boot-starter-json-3.5.9.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jdk8\2.19.4\jackson-datatype-jdk8-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\datatype\jackson-datatype-jsr310\2.19.4\jackson-datatype-jsr310-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\module\jackson-module-parameter-names\2.19.4\jackson-module-parameter-names-2.19.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-tomcat\3.5.9\spring-boot-starter-tomcat-3.5.9.jar  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-core\10.1.50\tomcat-embed-core-10.1.50.jar  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-websocket\10.1.50\tomcat-embed-websocket-10.1.50.jar  C:\Users\HP\.m2\repository\org\springframework\spring-web\6.2.15\spring-web-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-beans\6.2.15\spring-beans-6.2.15.jar  C:\Users\HP\.m2\repository\io\micrometer\micrometer-observation\1.15.7\micrometer-observation-1.15.7.jar  C:\Users\HP\.m2\repository\io\micrometer\micrometer-commons\1.15.7\micrometer-commons-1.15.7.jar  C:\Users\HP\.m2\repository\org\springframework\spring-webmvc\6.2.15\spring-webmvc-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-context\6.2.15\spring-context-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-expression\6.2.15\spring-expression-6.2.15.jar  C:\Users\HP\.m2\repository\com\googlecode\owasp-java-html-sanitizer\owasp-java-html-sanitizer\20220608.1\owasp-java-html-sanitizer-20220608.1.jar  C:\Users\HP\.m2\repository\com\google\guava\guava\30.1-jre\guava-30.1-jre.jar  C:\Users\HP\.m2\repository\com\google\guava\failureaccess\1.0.1\failureaccess-1.0.1.jar  C:\Users\HP\.m2\repository\com\google\guava\listenablefuture\9999.0-empty-to-avoid-conflict-with-guava\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar  C:\Users\HP\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar  C:\Users\HP\.m2\repository\com\google\j2objc\j2objc-annotations\1.3\j2objc-annotations-1.3.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-devtools\3.5.9\spring-boot-devtools-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot\3.5.9\spring-boot-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-autoconfigure\3.5.9\spring-boot-autoconfigure-3.5.9.jar  C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.36\lombok-1.18.36.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-test\3.5.9\spring-boot-starter-test-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test\3.5.9\spring-boot-test-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-test-autoconfigure\3.5.9\spring-boot-test-autoconfigure-3.5.9.jar  C:\Users\HP\.m2\repository\com\jayway\jsonpath\json-path\2.9.0\json-path-2.9.0.jar  C:\Users\HP\.m2\repository\jakarta\xml\bind\jakarta.xml.bind-api\4.0.4\jakarta.xml.bind-api-4.0.4.jar  C:\Users\HP\.m2\repository\jakarta\activation\jakarta.activation-api\2.1.4\jakarta.activation-api-2.1.4.jar  C:\Users\HP\.m2\repository\net\minidev\json-smart\2.5.2\json-smart-2.5.2.jar  C:\Users\HP\.m2\repository\net\minidev\accessors-smart\2.5.2\accessors-smart-2.5.2.jar  C:\Users\HP\.m2\repository\org\ow2\asm\asm\9.7.1\asm-9.7.1.jar  C:\Users\HP\.m2\repository\org\assertj\assertj-core\3.27.6\assertj-core-3.27.6.jar  C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy\1.17.8\byte-buddy-1.17.8.jar  C:\Users\HP\.m2\repository\org\awaitility\awaitility\4.2.2\awaitility-4.2.2.jar  C:\Users\HP\.m2\repository\org\hamcrest\hamcrest\3.0\hamcrest-3.0.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter\5.12.2\junit-jupiter-5.12.2.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-api\5.12.2\junit-jupiter-api-5.12.2.jar  C:\Users\HP\.m2\repository\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-commons\1.12.2\junit-platform-commons-1.12.2.jar  C:\Users\HP\.m2\repository\org\apiguardian\apiguardian-api\1.1.2\apiguardian-api-1.1.2.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-params\5.12.2\junit-jupiter-params-5.12.2.jar  C:\Users\HP\.m2\repository\org\junit\jupiter\junit-jupiter-engine\5.12.2\junit-jupiter-engine-5.12.2.jar  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-engine\1.12.2\junit-platform-engine-1.12.2.jar  C:\Users\HP\.m2\repository\org\mockito\mockito-core\5.17.0\mockito-core-5.17.0.jar  C:\Users\HP\.m2\repository\net\bytebuddy\byte-buddy-agent\1.17.8\byte-buddy-agent-1.17.8.jar  C:\Users\HP\.m2\repository\org\objenesis\objenesis\3.3\objenesis-3.3.jar  C:\Users\HP\.m2\repository\org\mockito\mockito-junit-jupiter\5.17.0\mockito-junit-jupiter-5.17.0.jar  C:\Users\HP\.m2\repository\org\skyscreamer\jsonassert\1.5.3\jsonassert-1.5.3.jar  C:\Users\HP\.m2\repository\com\vaadin\external\google\android-json\0.0.20131108.vaadin1\android-json-0.0.20131108.vaadin1.jar  C:\Users\HP\.m2\repository\org\springframework\spring-core\6.2.15\spring-core-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-jcl\6.2.15\spring-jcl-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-test\6.2.15\spring-test-6.2.15.jar  C:\Users\HP\.m2\repository\org\xmlunit\xmlunit-core\2.10.4\xmlunit-core-2.10.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-data-jpa\3.5.9\spring-boot-starter-data-jpa-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-jdbc\3.5.9\spring-boot-starter-jdbc-3.5.9.jar  C:\Users\HP\.m2\repository\com\zaxxer\HikariCP\6.3.3\HikariCP-6.3.3.jar  C:\Users\HP\.m2\repository\org\springframework\spring-jdbc\6.2.15\spring-jdbc-6.2.15.jar  C:\Users\HP\.m2\repository\org\hibernate\orm\hibernate-core\6.6.39.Final\hibernate-core-6.6.39.Final.jar  C:\Users\HP\.m2\repository\jakarta\persistence\jakarta.persistence-api\3.1.0\jakarta.persistence-api-3.1.0.jar  C:\Users\HP\.m2\repository\jakarta\transaction\jakarta.transaction-api\2.0.1\jakarta.transaction-api-2.0.1.jar  C:\Users\HP\.m2\repository\org\jboss\logging\jboss-logging\3.6.1.Final\jboss-logging-3.6.1.Final.jar  C:\Users\HP\.m2\repository\org\hibernate\common\hibernate-commons-annotations\7.0.3.Final\hibernate-commons-annotations-7.0.3.Final.jar  C:\Users\HP\.m2\repository\io\smallrye\jandex\3.2.0\jandex-3.2.0.jar  C:\Users\HP\.m2\repository\com\fasterxml\classmate\1.7.1\classmate-1.7.1.jar  C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-runtime\4.0.6\jaxb-runtime-4.0.6.jar  C:\Users\HP\.m2\repository\org\glassfish\jaxb\jaxb-core\4.0.6\jaxb-core-4.0.6.jar  C:\Users\HP\.m2\repository\org\eclipse\angus\angus-activation\2.0.3\angus-activation-2.0.3.jar  C:\Users\HP\.m2\repository\org\glassfish\jaxb\txw2\4.0.6\txw2-4.0.6.jar  C:\Users\HP\.m2\repository\com\sun\istack\istack-commons-runtime\4.1.2\istack-commons-runtime-4.1.2.jar  C:\Users\HP\.m2\repository\jakarta\inject\jakarta.inject-api\2.0.1\jakarta.inject-api-2.0.1.jar  C:\Users\HP\.m2\repository\org\antlr\antlr4-runtime\4.13.0\antlr4-runtime-4.13.0.jar  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-jpa\3.5.7\spring-data-jpa-3.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\data\spring-data-commons\3.5.7\spring-data-commons-3.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\spring-orm\6.2.15\spring-orm-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-tx\6.2.15\spring-tx-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-aspects\6.2.15\spring-aspects-6.2.15.jar  C:\Users\HP\.m2\repository\org\aspectj\aspectjweaver\1.9.25.1\aspectjweaver-1.9.25.1.jar  C:\Users\HP\.m2\repository\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-security\3.5.9\spring-boot-starter-security-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\spring-aop\6.2.15\spring-aop-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-config\6.5.7\spring-security-config-6.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-core\6.5.7\spring-security-core-6.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-crypto\6.5.7\spring-security-crypto-6.5.7.jar  C:\Users\HP\.m2\repository\org\springframework\security\spring-security-web\6.5.7\spring-security-web-6.5.7.jar  C:\Users\HP\.m2\repository\io\jsonwebtoken\jjwt\0.9.1\jjwt-0.9.1.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.4\jackson-databind-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.4\jackson-annotations-2.19.4.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.4\jackson-core-2.19.4.jar  C:\Users\HP\.m2\repository\javax\xml\bind\jaxb-api\2.3.1\jaxb-api-2.3.1.jar  C:\Users\HP\.m2\repository\javax\activation\javax.activation-api\1.2.0\javax.activation-api-1.2.0.jar  C:\Users\HP\.m2\repository\io\github\cdimascio\dotenv-java\3.0.0\dotenv-java-3.0.0.jar  C:\Users\HP\.m2\repository\org\apache\tika\tika-core\2.9.2\tika-core-2.9.2.jar  C:\Users\HP\.m2\repository\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar  C:\Users\HP\.m2\repository\com\bucket4j\bucket4j-core\8.10.1\bucket4j-core-8.10.1.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-validation\3.5.9\spring-boot-starter-validation-3.5.9.jar  C:\Users\HP\.m2\repository\org\apache\tomcat\embed\tomcat-embed-el\10.1.50\tomcat-embed-el-10.1.50.jar  C:\Users\HP\.m2\repository\org\hibernate\validator\hibernate-validator\8.0.3.Final\hibernate-validator-8.0.3.Final.jar  C:\Users\HP\.m2\repository\jakarta\validation\jakarta.validation-api\3.0.2\jakarta.validation-api-3.0.2.jar  C:\Users\HP\.m2\repository\com\github\ben-manes\caffeine\caffeine\3.1.8\caffeine-3.1.8.jar  C:\Users\HP\.m2\repository\org\checkerframework\checker-qual\3.37.0\checker-qual-3.37.0.jar  C:\Users\HP\.m2\repository\com\google\errorprone\error_prone_annotations\2.21.1\error_prone_annotations-2.21.1.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-starter-websocket\3.5.9\spring-boot-starter-websocket-3.5.9.jar  C:\Users\HP\.m2\repository\org\springframework\spring-messaging\6.2.15\spring-messaging-6.2.15.jar  C:\Users\HP\.m2\repository\org\springframework\spring-websocket\6.2.15\spring-websocket-6.2.15.jar  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-ui\2.2.0\springdoc-openapi-starter-webmvc-ui-2.2.0.jar  C:\Users\HP\.m2\repository\org\webjars\swagger-ui\5.2.0\swagger-ui-5.2.0.jar  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-webmvc-api\2.2.0\springdoc-openapi-starter-webmvc-api-2.2.0.jar  C:\Users\HP\.m2\repository\org\springdoc\springdoc-openapi-starter-common\2.2.0\springdoc-openapi-starter-common-2.2.0.jar  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-core-jakarta\2.2.15\swagger-core-jakarta-2.2.15.jar  C:\Users\HP\.m2\repository\org\apache\commons\commons-lang3\3.17.0\commons-lang3-3.17.0.jar  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-annotations-jakarta\2.2.15\swagger-annotations-jakarta-2.2.15.jar  C:\Users\HP\.m2\repository\io\swagger\core\v3\swagger-models-jakarta\2.2.15\swagger-models-jakarta-2.2.15.jar  C:\Users\HP\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.4\jackson-dataformat-yaml-2.19.4.jar  C:\Users\HP\.m2\repository\org\springframework\boot\spring-boot-testcontainers\3.5.9\spring-boot-testcontainers-3.5.9.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers\2.0.5\testcontainers-2.0.5.jar  C:\Users\HP\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar  C:\Users\HP\.m2\repository\commons-codec\commons-codec\1.18.0\commons-codec-1.18.0.jar  C:\Users\HP\.m2\repository\org\rnorth\duct-tape\duct-tape\1.0.8\duct-tape-1.0.8.jar  C:\Users\HP\.m2\repository\org\jetbrains\annotations\17.0.0\annotations-17.0.0.jar  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-api\3.7.1\docker-java-api-3.7.1.jar  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport-zerodep\3.7.1\docker-java-transport-zerodep-3.7.1.jar  C:\Users\HP\.m2\repository\com\github\docker-java\docker-java-transport\3.7.1\docker-java-transport-3.7.1.jar  C:\Users\HP\.m2\repository\net\java\dev\jna\jna\5.18.1\jna-5.18.1.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-junit-jupiter\2.0.5\testcontainers-junit-jupiter-2.0.5.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-mysql\2.0.5\testcontainers-mysql-2.0.5.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-jdbc\2.0.5\testcontainers-jdbc-2.0.5.jar  C:\Users\HP\.m2\repository\org\testcontainers\testcontainers-database-commons\2.0.5\testcontainers-database-commons-2.0.5.jar  C:\Users\HP\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\surefire-junit-platform\3.5.4\surefire-junit-platform-3.5.4.jar  C:\Users\HP\.m2\repository\org\apache\maven\surefire\common-java5\3.5.4\common-java5-3.5.4.jar  C:\Users\HP\.m2\repository\org\junit\platform\junit-platform-launcher\1.12.2\junit-platform-launcher-1.12.2.jar
[DEBUG] boot(compact) classpath:  surefire-booter-3.5.4.jar  surefire-api-3.5.4.jar  surefire-extensions-spi-3.5.4.jar  surefire-shared-utils-3.5.4.jar  surefire-logger-api-3.5.4.jar  test-classes  classes  spring-boot-starter-web-3.5.9.jar  spring-boot-starter-3.5.9.jar  spring-boot-starter-logging-3.5.9.jar  logback-classic-1.5.22.jar  logback-core-1.5.22.jar  log4j-to-slf4j-2.24.3.jar  log4j-api-2.24.3.jar  jul-to-slf4j-2.0.17.jar  jakarta.annotation-api-2.1.1.jar  snakeyaml-2.4.jar  spring-boot-starter-json-3.5.9.jar  jackson-datatype-jdk8-2.19.4.jar  jackson-datatype-jsr310-2.19.4.jar  jackson-module-parameter-names-2.19.4.jar  spring-boot-starter-tomcat-3.5.9.jar  tomcat-embed-core-10.1.50.jar  tomcat-embed-websocket-10.1.50.jar  spring-web-6.2.15.jar  spring-beans-6.2.15.jar  micrometer-observation-1.15.7.jar  micrometer-commons-1.15.7.jar  spring-webmvc-6.2.15.jar  spring-context-6.2.15.jar  spring-expression-6.2.15.jar  owasp-java-html-sanitizer-20220608.1.jar  guava-30.1-jre.jar  failureaccess-1.0.1.jar  listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar  jsr305-3.0.2.jar  j2objc-annotations-1.3.jar  spring-boot-devtools-3.5.9.jar  spring-boot-3.5.9.jar  spring-boot-autoconfigure-3.5.9.jar  lombok-1.18.36.jar  spring-boot-starter-test-3.5.9.jar  spring-boot-test-3.5.9.jar  spring-boot-test-autoconfigure-3.5.9.jar  json-path-2.9.0.jar  jakarta.xml.bind-api-4.0.4.jar  jakarta.activation-api-2.1.4.jar  json-smart-2.5.2.jar  accessors-smart-2.5.2.jar  asm-9.7.1.jar  assertj-core-3.27.6.jar  byte-buddy-1.17.8.jar  awaitility-4.2.2.jar  hamcrest-3.0.jar  junit-jupiter-5.12.2.jar  junit-jupiter-api-5.12.2.jar  opentest4j-1.3.0.jar  junit-platform-commons-1.12.2.jar  apiguardian-api-1.1.2.jar  junit-jupiter-params-5.12.2.jar  junit-jupiter-engine-5.12.2.jar  junit-platform-engine-1.12.2.jar  mockito-core-5.17.0.jar  byte-buddy-agent-1.17.8.jar  objenesis-3.3.jar  mockito-junit-jupiter-5.17.0.jar  jsonassert-1.5.3.jar  android-json-0.0.20131108.vaadin1.jar  spring-core-6.2.15.jar  spring-jcl-6.2.15.jar  spring-test-6.2.15.jar  xmlunit-core-2.10.4.jar  spring-boot-starter-data-jpa-3.5.9.jar  spring-boot-starter-jdbc-3.5.9.jar  HikariCP-6.3.3.jar  spring-jdbc-6.2.15.jar  hibernate-core-6.6.39.Final.jar  jakarta.persistence-api-3.1.0.jar  jakarta.transaction-api-2.0.1.jar  jboss-logging-3.6.1.Final.jar  hibernate-commons-annotations-7.0.3.Final.jar  jandex-3.2.0.jar  classmate-1.7.1.jar  jaxb-runtime-4.0.6.jar  jaxb-core-4.0.6.jar  angus-activation-2.0.3.jar  txw2-4.0.6.jar  istack-commons-runtime-4.1.2.jar  jakarta.inject-api-2.0.1.jar  antlr4-runtime-4.13.0.jar  spring-data-jpa-3.5.7.jar  spring-data-commons-3.5.7.jar  spring-orm-6.2.15.jar  spring-tx-6.2.15.jar  spring-aspects-6.2.15.jar  aspectjweaver-1.9.25.1.jar  mysql-connector-j-9.5.0.jar  spring-boot-starter-security-3.5.9.jar  spring-aop-6.2.15.jar  spring-security-config-6.5.7.jar  spring-security-core-6.5.7.jar  spring-security-crypto-6.5.7.jar  spring-security-web-6.5.7.jar  jjwt-0.9.1.jar  jackson-databind-2.19.4.jar  jackson-annotations-2.19.4.jar  jackson-core-2.19.4.jar  jaxb-api-2.3.1.jar  javax.activation-api-1.2.0.jar  dotenv-java-3.0.0.jar  tika-core-2.9.2.jar  slf4j-api-2.0.17.jar  bucket4j-core-8.10.1.jar  spring-boot-starter-validation-3.5.9.jar  tomcat-embed-el-10.1.50.jar  hibernate-validator-8.0.3.Final.jar  jakarta.validation-api-3.0.2.jar  caffeine-3.1.8.jar  checker-qual-3.37.0.jar  error_prone_annotations-2.21.1.jar  spring-boot-starter-websocket-3.5.9.jar  spring-messaging-6.2.15.jar  spring-websocket-6.2.15.jar  springdoc-openapi-starter-webmvc-ui-2.2.0.jar  swagger-ui-5.2.0.jar  springdoc-openapi-starter-webmvc-api-2.2.0.jar  springdoc-openapi-starter-common-2.2.0.jar  swagger-core-jakarta-2.2.15.jar  commons-lang3-3.17.0.jar  swagger-annotations-jakarta-2.2.15.jar  swagger-models-jakarta-2.2.15.jar  jackson-dataformat-yaml-2.19.4.jar  spring-boot-testcontainers-3.5.9.jar  testcontainers-2.0.5.jar  commons-compress-1.28.0.jar  commons-codec-1.18.0.jar  duct-tape-1.0.8.jar  annotations-17.0.0.jar  docker-java-api-3.7.1.jar  docker-java-transport-zerodep-3.7.1.jar  docker-java-transport-3.7.1.jar  jna-5.18.1.jar  testcontainers-junit-jupiter-2.0.5.jar  testcontainers-mysql-2.0.5.jar  testcontainers-jdbc-2.0.5.jar  testcontainers-database-commons-2.0.5.jar  commons-io-2.20.0.jar  surefire-junit-platform-3.5.4.jar  common-java5-3.5.4.jar  junit-platform-launcher-1.12.2.jar
[DEBUG] Forking command line: cmd.exe /X /C ""C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin\java" -jar C:\Users\HP\AppData\Local\Temp\surefire14004511084497350641\surefirebooter-20260922005318224_3.jar C:\Users\HP\AppData\Local\Temp\surefire14004511084497350641 2026-09-22T00-53-17_848-jvmRun1 surefire-20260922005318224_1tmp surefire_0-20260922005318224_2tmp"
[DEBUG] Fork Channel [1] connected to the client.
[INFO] Running com.zirocraft.billingsoftware.BillingsoftwareApplicationTests
00:53:19.677 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.BillingsoftwareApplicationTests]: BillingsoftwareApplicationTests does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:19.929 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.BillingsoftwareApplicationTests
00:53:20.147 [main] INFO org.testcontainers.images.PullPolicy -- Image pull policy will be performed by: DefaultPullPolicy()
00:53:20.152 [main] INFO org.testcontainers.utility.ImageNameSubstitutor -- Image name substitution will be performed by: DefaultImageNameSubstitutor (composite of 'ConfigurationFileImageNameSubstitutor' and 'PrefixingImageNameSubstitutor')
00:53:20.202 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
00:53:20.511 [main] INFO org.testcontainers.dockerclient.DockerClientProviderStrategy -- Loaded org.testcontainers.dockerclient.NpipeSocketClientProviderStrategy from ~/.testcontainers.properties, will try it first
00:53:20.528 [main] INFO org.testcontainers.dockerclient.DockerMachineClientProviderStrategy -- docker-machine executable was not found on PATH ([C:\Program Files\Eclipse Adoptium\jdk-21.0.6.7-hotspot\bin, C:\Program Files (x86)\Common Files\Intel\Shared Files\cpp\bin\Intel64, C:\WINDOWS\system32, C:\WINDOWS, C:\WINDOWS\System32\Wbem, C:\WINDOWS\System32\WindowsPowerShell\v1.0\, C:\WINDOWS\System32\OpenSSH\, C:\xampp\php, C:\Program Files\Git\cmd, C:\ProgramData\chocolatey\bin, %NVM_HOME%, %NVM_SYMLINK%, C:\Program Files\nodejs\, C:\ffmpeg\bin, C:\Users\HP\AppData\Local\Programs\Python\Python310\Scripts\, C:\Users\HP\AppData\Local\Programs\Python\Python310\, C:\Users\HP\AppData\Local\Programs\Python\Python313\Scripts\, C:\Users\HP\AppData\Local\Programs\Python\Python313\, C:\Users\HP\AppData\Local\Programs\Python\Python37\Scripts\, C:\Users\HP\AppData\Local\Programs\Python\Python37\, C:\Users\HP\AppData\Local\Microsoft\WindowsApps, C:\Users\HP\AppData\Local\Programs\Microsoft VS Code\bin, C:\Users\HP\AppData\Local\Android\Sdk\cmdline-tools\latest\bin, %NVM_HOME%, %NVM_SYMLINK%, C:\Users\HP\AppData\Roaming\npm, C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\bin, C:\apache-maven-3.9.5\bin, , C:\Users\HP\AppData\Local\Programs\DockerDesktop\resources\bin])
00:53:20.529 [main] ERROR org.testcontainers.dockerclient.DockerClientProviderStrategy -- Could not find a valid Docker environment. Please check configuration. Attempted configurations were:
As no valid configuration was found, execution cannot continue.
See https://java.testcontainers.org/on_failure.html for more details.
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 1.156 s <<< FAILURE! -- in com.zirocraft.billingsoftware.BillingsoftwareApplicationTests
[ERROR] com.zirocraft.billingsoftware.BillingsoftwareApplicationTests -- Time elapsed: 1.156 s <<< ERROR!
java.lang.IllegalStateException: Could not find a valid Docker environment. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.lambda$getFirstValidStrategy$7(DockerClientProviderStrategy.java:274)
at java.base/java.util.Optional.orElseThrow(Optional.java:403)
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:265)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.infrastructure.TestcontainersSmokeTest
00:53:20.547 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.013 s <<< FAILURE! -- in com.zirocraft.billingsoftware.infrastructure.TestcontainersSmokeTest
[ERROR] com.zirocraft.billingsoftware.infrastructure.TestcontainersSmokeTest -- Time elapsed: 0.013 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.TenantFilterAuthenticatedInvocationTest
00:53:20.586 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.TenantFilterAuthenticatedInvocationTest]: TenantFilterAuthenticatedInvocationTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.620 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.TenantFilterAuthenticatedInvocationTest
00:53:20.627 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.061 s <<< FAILURE! -- in com.zirocraft.billingsoftware.TenantFilterAuthenticatedInvocationTest
[ERROR] com.zirocraft.billingsoftware.TenantFilterAuthenticatedInvocationTest -- Time elapsed: 0.061 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.TenantFilterChainDiagnosticTest
00:53:20.656 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.TenantFilterChainDiagnosticTest]: TenantFilterChainDiagnosticTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.674 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.TenantFilterChainDiagnosticTest
00:53:20.679 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.049 s <<< FAILURE! -- in com.zirocraft.billingsoftware.TenantFilterChainDiagnosticTest
[ERROR] com.zirocraft.billingsoftware.TenantFilterChainDiagnosticTest -- Time elapsed: 0.049 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.TenantFilterInvocationTest
00:53:20.701 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.TenantFilterInvocationTest]: TenantFilterInvocationTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.717 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.TenantFilterInvocationTest
00:53:20.720 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.030 s <<< FAILURE! -- in com.zirocraft.billingsoftware.TenantFilterInvocationTest
[ERROR] com.zirocraft.billingsoftware.TenantFilterInvocationTest -- Time elapsed: 0.030 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.TenantFilterRegistrationTest
00:53:20.736 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.TenantFilterRegistrationTest]: TenantFilterRegistrationTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.748 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.TenantFilterRegistrationTest
00:53:20.751 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.029 s <<< FAILURE! -- in com.zirocraft.billingsoftware.TenantFilterRegistrationTest
[ERROR] com.zirocraft.billingsoftware.TenantFilterRegistrationTest -- Time elapsed: 0.029 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.TenantFilterSessionLifecycleDiagnosticTest
00:53:20.769 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.TenantFilterSessionLifecycleDiagnosticTest]: TenantFilterSessionLifecycleDiagnosticTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.786 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.TenantFilterSessionLifecycleDiagnosticTest
00:53:20.789 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.034 s <<< FAILURE! -- in com.zirocraft.billingsoftware.TenantFilterSessionLifecycleDiagnosticTest
[ERROR] com.zirocraft.billingsoftware.TenantFilterSessionLifecycleDiagnosticTest -- Time elapsed: 0.034 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.TenantFilterStateDiagnosticTest
00:53:20.807 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.TenantFilterStateDiagnosticTest]: TenantFilterStateDiagnosticTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.821 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.TenantFilterStateDiagnosticTest
00:53:20.824 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.027 s <<< FAILURE! -- in com.zirocraft.billingsoftware.TenantFilterStateDiagnosticTest
[ERROR] com.zirocraft.billingsoftware.TenantFilterStateDiagnosticTest -- Time elapsed: 0.027 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.TenantIsolationHttpIntegrationTest
00:53:20.837 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.TenantIsolationHttpIntegrationTest]: TenantIsolationHttpIntegrationTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.852 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.TenantIsolationHttpIntegrationTest
00:53:20.854 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.031 s <<< FAILURE! -- in com.zirocraft.billingsoftware.TenantIsolationHttpIntegrationTest
[ERROR] com.zirocraft.billingsoftware.TenantIsolationHttpIntegrationTest -- Time elapsed: 0.031 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[INFO] Running com.zirocraft.billingsoftware.UserRepositoryIntegrationTest
00:53:20.874 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.zirocraft.billingsoftware.UserRepositoryIntegrationTest]: UserRepositoryIntegrationTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
00:53:20.881 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.zirocraft.billingsoftware.BillingsoftwareApplication for test class com.zirocraft.billingsoftware.UserRepositoryIntegrationTest
00:53:20.885 [main] INFO org.testcontainers.DockerClientFactory -- Testcontainers version: 2.0.5
[ERROR] Tests run: 1, Failures: 0, Errors: 1, Skipped: 0, Time elapsed: 0.029 s <<< FAILURE! -- in com.zirocraft.billingsoftware.UserRepositoryIntegrationTest
[ERROR] com.zirocraft.billingsoftware.UserRepositoryIntegrationTest -- Time elapsed: 0.029 s <<< ERROR!
java.lang.IllegalStateException: Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
at org.testcontainers.dockerclient.DockerClientProviderStrategy.getFirstValidStrategy(DockerClientProviderStrategy.java:229)
at org.testcontainers.DockerClientFactory.getOrInitializeStrategy(DockerClientFactory.java:154)
at org.testcontainers.DockerClientFactory.client(DockerClientFactory.java:196)
at org.testcontainers.DockerClientFactory$1.getDockerClient(DockerClientFactory.java:108)
at com.github.dockerjava.api.DockerClientDelegate.authConfig(DockerClientDelegate.java:111)
at org.testcontainers.containers.GenericContainer.start(GenericContainer.java:316)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.start(TestcontainersExtension.java:276)
at org.testcontainers.junit.jupiter.TestcontainersExtension$StoreAdapter.access$200(TestcontainersExtension.java:263)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$4(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.lambda$startContainers$5(TestcontainersExtension.java:83)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)
at org.testcontainers.junit.jupiter.TestcontainersExtension.startContainers(TestcontainersExtension.java:83)
at org.testcontainers.junit.jupiter.TestcontainersExtension.beforeAll(TestcontainersExtension.java:57)
at java.base/java.util.ArrayList.forEach(ArrayList.java:1596)

[DEBUG] Closing the fork 1 after saying GoodBye.
[INFO]
[INFO] Results:
[INFO]
[ERROR] Errors:
[ERROR]   BillingsoftwareApplicationTests ┬╗ IllegalState Could not find a valid Docker environment. Please see logs and check configuration
[ERROR]   TenantFilterAuthenticatedInvocationTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[ERROR]   TenantFilterChainDiagnosticTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[ERROR]   TenantFilterInvocationTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[ERROR]   TenantFilterRegistrationTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[ERROR]   TenantFilterSessionLifecycleDiagnosticTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration                                                                                                                                                                             
[ERROR]   TenantFilterStateDiagnosticTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[ERROR]   TenantIsolationHttpIntegrationTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[ERROR]   UserRepositoryIntegrationTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[ERROR]   TestcontainersSmokeTest ┬╗ IllegalState Previous attempts to find a Docker environment failed. Will not retry. Please see logs and check configuration
[INFO]
[ERROR] Tests run: 10, Failures: 0, Errors: 10, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  15.043 s
[INFO] Finished at: 2026-09-22T00:53:20+07:00
[INFO] ------------------------------------------------------------------------
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test (default-test) on project billingsoftware:
[ERROR]
[ERROR] See C:\Users\HP\Documents\SpringBootPOSV2\backend\target\surefire-reports for the individual test results.
[ERROR] See dump files (if any exist) [date].dump, [date]-jvmRun[N].dump and [date].dumpstream.
[ERROR] -> [Help 1]
org.apache.maven.lifecycle.LifecycleExecutionException: Failed to execute goal org.apache.maven.plugins:maven-surefire-plugin:3.5.4:test (default-test) on project billingsoftware:

See C:\Users\HP\Documents\SpringBootPOSV2\backend\target\surefire-reports for the individual test results.                                                                      
See dump files (if any exist) [date].dump, [date]-jvmRun[N].dump and [date].dumpstream.                                                                                         
at org.apache.maven.lifecycle.internal.MojoExecutor.doExecute2 (MojoExecutor.java:333)
at org.apache.maven.lifecycle.internal.MojoExecutor.doExecute (MojoExecutor.java:316)
at org.apache.maven.lifecycle.internal.MojoExecutor.execute (MojoExecutor.java:212)
at org.apache.maven.lifecycle.internal.MojoExecutor.execute (MojoExecutor.java:174)
at org.apache.maven.lifecycle.internal.MojoExecutor.access$000 (MojoExecutor.java:75)
at org.apache.maven.lifecycle.internal.MojoExecutor$1.run (MojoExecutor.java:162)
at org.apache.maven.plugin.DefaultMojosExecutionStrategy.execute (DefaultMojosExecutionStrategy.java:39)
at org.apache.maven.lifecycle.internal.MojoExecutor.execute (MojoExecutor.java:159)
at org.apache.maven.lifecycle.internal.LifecycleModuleBuilder.buildProject (LifecycleModuleBuilder.java:105)
at org.apache.maven.lifecycle.internal.LifecycleModuleBuilder.buildProject (LifecycleModuleBuilder.java:73)
at org.apache.maven.lifecycle.internal.builder.singlethreaded.SingleThreadedBuilder.build (SingleThreadedBuilder.java:53)
at org.apache.maven.lifecycle.internal.LifecycleStarter.execute (LifecycleStarter.java:118)
at org.apache.maven.DefaultMaven.doExecute (DefaultMaven.java:261)
at org.apache.maven.DefaultMaven.doExecute (DefaultMaven.java:173)
at org.apache.maven.DefaultMaven.execute (DefaultMaven.java:101)
at org.apache.maven.cli.MavenCli.execute (MavenCli.java:906)
at org.apache.maven.cli.MavenCli.doMain (MavenCli.java:283)
at org.apache.maven.cli.MavenCli.main (MavenCli.java:206)
at jdk.internal.reflect.DirectMethodHandleAccessor.invoke (DirectMethodHandleAccessor.java:103)
at java.lang.reflect.Method.invoke (Method.java:580)
at org.codehaus.plexus.classworlds.launcher.Launcher.launchEnhanced (Launcher.java:283)
at org.codehaus.plexus.classworlds.launcher.Launcher.launch (Launcher.java:226)
at org.codehaus.plexus.classworlds.launcher.Launcher.mainWithExitCode (Launcher.java:407)
at org.codehaus.plexus.classworlds.launcher.Launcher.main (Launcher.java:348)
Caused by: org.apache.maven.plugin.MojoFailureException:

See C:\Users\HP\Documents\SpringBootPOSV2\backend\target\surefire-reports for the individual test results.                                                                      
See dump files (if any exist) [date].dump, [date]-jvmRun[N].dump and [date].dumpstream.                                                                                         
at org.apache.maven.plugin.surefire.SurefireHelper.throwException (SurefireHelper.java:247)
at org.apache.maven.plugin.surefire.SurefireHelper.reportExecution (SurefireHelper.java:159)
at org.apache.maven.plugin.surefire.SurefireMojo.handleSummary (SurefireMojo.java:547)
at org.apache.maven.plugin.surefire.AbstractSurefireMojo.executeAfterPreconditionsChecked (AbstractSurefireMojo.java:1147)
at org.apache.maven.plugin.surefire.AbstractSurefireMojo.execute (AbstractSurefireMojo.java:969)
at org.apache.maven.plugin.DefaultBuildPluginManager.executeMojo (DefaultBuildPluginManager.java:126)
at org.apache.maven.lifecycle.internal.MojoExecutor.doExecute2 (MojoExecutor.java:328)
at org.apache.maven.lifecycle.internal.MojoExecutor.doExecute (MojoExecutor.java:316)
at org.apache.maven.lifecycle.internal.MojoExecutor.execute (MojoExecutor.java:212)
at org.apache.maven.lifecycle.internal.MojoExecutor.execute (MojoExecutor.java:174)
at org.apache.maven.lifecycle.internal.MojoExecutor.access$000 (MojoExecutor.java:75)
at org.apache.maven.lifecycle.internal.MojoExecutor$1.run (MojoExecutor.java:162)
at org.apache.maven.plugin.DefaultMojosExecutionStrategy.execute (DefaultMojosExecutionStrategy.java:39)
at org.apache.maven.lifecycle.internal.MojoExecutor.execute (MojoExecutor.java:159)
at org.apache.maven.lifecycle.internal.LifecycleModuleBuilder.buildProject (LifecycleModuleBuilder.java:105)
at org.apache.maven.lifecycle.internal.LifecycleModuleBuilder.buildProject (LifecycleModuleBuilder.java:73)
at org.apache.maven.lifecycle.internal.builder.singlethreaded.SingleThreadedBuilder.build (SingleThreadedBuilder.java:53)
at org.apache.maven.lifecycle.internal.LifecycleStarter.execute (LifecycleStarter.java:118)
at org.apache.maven.DefaultMaven.doExecute (DefaultMaven.java:261)
at org.apache.maven.DefaultMaven.doExecute (DefaultMaven.java:173)
at org.apache.maven.DefaultMaven.execute (DefaultMaven.java:101)
at org.apache.maven.cli.MavenCli.execute (MavenCli.java:906)
at org.apache.maven.cli.MavenCli.doMain (MavenCli.java:283)
at org.apache.maven.cli.MavenCli.main (MavenCli.java:206)
at jdk.internal.reflect.DirectMethodHandleAccessor.invoke (DirectMethodHandleAccessor.java:103)
at java.lang.reflect.Method.invoke (Method.java:580)
at org.codehaus.plexus.classworlds.launcher.Launcher.launchEnhanced (Launcher.java:283)
at org.codehaus.plexus.classworlds.launcher.Launcher.launch (Launcher.java:226)
at org.codehaus.plexus.classworlds.launcher.Launcher.mainWithExitCode (Launcher.java:407)
at org.codehaus.plexus.classworlds.launcher.Launcher.main (Launcher.java:348)
[ERROR]
[ERROR]
[ERROR] For more information about the errors and possible solutions, please read the following articles:
[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoFailureException
[DEBUG] Shutting down adapter factory; available factories [file-lock, rwlock-local, semaphore-local, noop]; available name mappers [discriminating, file-gav, file-hgav, file-static, gav, static]
[DEBUG] Shutting down 'file-lock' factory
[DEBUG] Shutting down 'rwlock-local' factory
[DEBUG] Shutting down 'semaphore-local' factory
[DEBUG] Shutting down 'noop' factory
PS C:\Users\HP\Documents\SpringBootPOSV2\backend> 