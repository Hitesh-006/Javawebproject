# OOP with Java: Case Study Web Apps

Five small web apps written in **Java**, one for each module:

- **Quiz Show** (Module 1)
- **Student Records** (Module 2)
- **Vehicle Depot** (Module 3)
- **Bank Simulator** (Module 4)
- **Mini Shop** (Module 5)

## How to run

You need JDK 11 or newer. Check with `javac -version`.

- **Windows:** double-click `run.bat`
- **Mac / Linux:** run `./run.sh`

Then open **http://localhost:8080** in your browser. Press **Ctrl + C** to stop.

## Folders

```
src/       all the Java code
  Main.java      starts the web server
  quiz/          Module 1: questions, answer checking, score and grade
  students/      Module 2: Student class
  fleet/         Module 3: Vehicle, Car, ElectricCar, Truck, interfaces
  bank/          Module 4: Account, exceptions, threads
  shop/          Module 5: enums, Product, generic Catalog and Pair
  web/           helpers to send data to the browser
public/    the web pages (screens only)
```

## How it works

1. You click a button on the web page.
2. The page sends a request to the Java program.
3. The Java classes do the work (create objects, throw exceptions, run threads).
4. Java sends the result back, and the page shows it.

The web pages only show the screens. All the logic is in Java.
The web server comes built into Java (`HttpServer`), so nothing else needs to be installed.

## Put it online (Render, free)

The project includes a `Dockerfile`, which tells the hosting site how to build and run it.

1. **Upload to GitHub.** Make a free account at github.com, click **New repository**, name it
   (for example `java-case-studies`), make it **Public**, and create it. Then click
   **uploading an existing file** and drag in everything inside this folder
   (`src`, `public`, `Dockerfile`, `README.md`, `run.bat`, `run.sh`). Do not upload the `out` folder.
   Click **Commit changes**.
2. **Create the web service.** Make a free account at render.com (you can sign in with GitHub).
   Click **New** → **Web Service**, choose your repository, and set:
   - **Language / Runtime:** Docker
   - **Instance type:** Free
3. Click **Deploy**. The first build takes a few minutes. When the log says
   `Open http://localhost:...`, your site is live at the address Render shows,
   such as `https://java-case-studies.onrender.com`.

The server reads the port from the `PORT` setting that Render provides, so nothing needs changing.

**Good to know:**
- On the free plan the site sleeps after 15 minutes with no visitors. The next visit takes about a minute to wake it up.
  Open the link a couple of minutes before you present.
- All visitors share the same data (one quiz game, one cart, one bank). Everything resets when the site restarts or sleeps.
