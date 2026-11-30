package edu.usfca.cs272.lectures.jdbc;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;

import org.eclipse.jetty.ee11.servlet.ServletContextHandler;
import org.eclipse.jetty.ee11.servlet.ServletHolder;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.server.handler.DefaultHandler;

/// Demonstrates how to interact with a database server using JDBC and Jetty.
/// Starts a Jetty server on port `8080` backed by a SQLite database containing
/// the faculty tables from the Relational Databases examples.
///
/// @see FacultyServlet
/// @see SQLiteConnector
///
/// @author CS 272 Software Development (University of San Francisco)
/// @author Claude Opus 5.5 (Anthropic)
/// @version Fall 2026
public class FacultyServer {
	/// Prevents instantiation of this class, since it only provides a
	/// [#main(String\[\])] method.
	private FacultyServer() {
	}

	/// Creates a database connection and Jetty server to allow users to interact
	/// with the faculty tables from the Relational Databases examples. Verifies
	/// the `faculty_names`, `faculty_github`, and `faculty_courses` tables exist
	/// before starting the server.
	///
	/// @param args the first argument, if present, is used as the database file
	///   name within `src/main/resources/jdbc` (defaults to `faculty.db`)
	/// @throws Exception if unable to connect to the database or start the server
	public static void main(String[] args) throws Exception {
		Path base = Path.of("src", "main", "resources", "jdbc");
		Path file = base.resolve("faculty.db");

		if (args.length > 0) {
			file = base.resolve(args[0]);
		}

		// Attempt to connect to database and create servlet
		SQLiteConnector connector = new SQLiteConnector(file);
		Set<String> expected = Set.of("faculty_names", "faculty_github", "faculty_courses");

		// Test database connection and setup
		try (Connection db = connector.getConnection()) {
			Set<String> tables = connector.getTables(db);
			System.out.println("Tables: " + tables);

			if (!tables.containsAll(expected)) {
				throw new SQLException("Missing required faculty tables in database.");
			}
		}

		// Default handler for favicon.ico requests
		ContextHandler defaultHandler = new ContextHandler("/favicon.ico");
		defaultHandler.setHandler(new DefaultHandler());

		// Main servlet handler
		FacultyServlet servlet = new FacultyServlet(connector);
		ServletContextHandler servletHandler = new ServletContextHandler();
		servletHandler.addServlet(new ServletHolder(servlet), "/");

		Handler.Sequence handlers = new Handler.Sequence(defaultHandler, servletHandler);

		// Only setup server if we made it this far (otherwise an exception thrown)
		Server server = new Server(8080);
		server.setHandler(handlers);
		server.start();
		server.join();
	}
}
