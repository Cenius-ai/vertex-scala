# Installation Guide

Follow these steps to set up and run Vertex on your local machine.

## 1. Prerequisites

- **Scala + sbt** (sbt will download the appropriate Scala version automatically)
- **Java Development Kit (JDK)** – ensure a JDK compatible with sbt is installed (sbt typically bundles its own launcher, but a JDK is required)

## 2. Get the Code

Clone the project repository:

```bash
git clone <repository-url>
cd vertex
```

## 3. Environment Configuration

Copy the example environment file to create your own configuration:

```bash
cp .env.example .env
```

Edit `.env` if you need to override any default settings (e.g., database path, secret keys). The embedded H2 database is used by default and the application includes an evolution script (`conf/evolutions/default/1.sql`) to set up the schema automatically on first run.

## 4. Install Dependencies and Compile

Launch the sbt console and let it resolve dependencies:

```bash
sbt compile
```

This will download all required libraries as defined in `build.sbt` and compile the project.

## 5. Run the Development Server

Start the application with:

```bash
sbt run
```

The server will start on `http://localhost:9000` by default. The embedded H2 database will be initialized and seeded with demo data automatically.

## 6. Production Build

For production deployment, package the application using sbt’s `dist` task (not included in the default facts, but standard for Play projects). Consult the Play documentation for deployment options.

## 7. Troubleshooting

- **Port already in use:** Change the port by editing `conf/application.conf` and set `play.server.http.port`.
- **Database file locked:** Stop any running instance of the application and remove the `data/` directory if you need a fresh start (this will delete all data).
- **sbt compilation errors:** Ensure you are using a compatible JDK version. Run `sbt clean` to clear cached build artifacts before retrying.