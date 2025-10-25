$env:JAVA_HOME = 'C:\Program Files\Java'
$env:Path = "$env:JAVA_HOME\bin;C:\Users\Rayen Labidi\apache-maven-3.9.6\bin;$env:Path"
& mvn $args
