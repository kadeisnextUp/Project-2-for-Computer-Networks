# Programming Project #2 
Shifan Rashid, Oriana Hernandez, and Kaden Sawyer

Simple Bulleting Board Using Socket Programming. Part 1 (public board) and part 2 (5 private groups) are in the same program, so a user can use both without reconnecting. 

## Requirements
Java JDK 11 or newer. We tested the project with OpenJDK 25 on Windows (Also ran in IntelliJ with OpenJDK 26). 
No other libraries are needed.

If you do not have a JDK, you can download one (Temurin) at https://adoptium.net/temurin/releases.

## Compilation Step

- Open a terminal in the folder with the project .Java files and run:

  ````
  javac *.java
  ````

## Running the Client and Server sides

1. First start the server (default port 5000, or give a port from 1024 to 65535). It stays running and waits for clients. to stop; Ctrl+C

````
java BulletinServer 5000
````

2. Open a new terminal window for each user and start a client:

````
java BulletinClient
````

3. In the client, connect and choose a username:

````
%connect localhost 5000
````

## Notes
The commands are the ones listed in the assignment. For additional information on how to use each command you can type the following command on the client side: 

```
%help
```

## Issues Encountered and What we did to Fix it

The client displayed “ Disconnected from the server ” after login and
whenever a user entered `%groups`, even though the connection remained
active. We traced this to a missing `break` statement in the `case "GROUPS"` block
of `ServerListener.printReply()`. This as a result, printed the disconnect message. Adding the missing `break` fixed
the issue.
