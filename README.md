# Brainrot Defender

A Java Swing game with a custom 3D renderer, enemy waves, a practice mode, quizzes, upgrades, and a local leaderboard.

## Run locally

Install JDK 17 or newer and run these commands from the repository root.

```sh
javac -d out src/*.java
java -cp out BrainrotDefender
```

In IntelliJ IDEA, open the repository folder and run `BrainrotDefender.main` with the repository root as the working directory. The game loads images and quiz questions from `src` and saves leaderboard data in `src/textFiles`.
