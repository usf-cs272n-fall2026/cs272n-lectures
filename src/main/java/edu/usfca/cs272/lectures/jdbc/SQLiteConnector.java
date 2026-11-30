package edu.usfca.cs272.lectures.jdbc;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/// This class is designed to test your database configuration. You need to have
/// a database file already created.
///
/// @author CS 272 Software Development (University of San Francisco)
/// @author Claude Opus 5.5 (Anthropic)
/// @version Fall 2026
public class SQLiteConnector {
	/// URI to use when connecting to database. Should be in the format
	/// `jdbc:subprotocol:database`.
	public final String uri;

	/// Creates a connector to the provided database file.
	///
	/// @param path path to the database file
	/// @throws FileNotFoundException if unable to read database file
	public SQLiteConnector(Path path) throws FileNotFoundException {
		if (!Files.isReadable(path)) {
			throw new FileNotFoundException(path.toString());
		}

		uri = String.format("jdbc:sqlite:%s", path.normalize().toString());
	}

	/// Attempts to connect to database.
	///
	/// @return database connection
	/// @throws SQLException if unable to establish database connection
	public Connection getConnection() throws SQLException {
		Connection dbConnection = DriverManager.getConnection(uri);
		dbConnection.setAutoCommit(true);
		return dbConnection;
	}

	/// Opens a database connection and returns a set of found tables. Will
	/// return an empty set if there are no results.
	///
	/// @param db the active database connection
	/// @return set of tables
	/// @throws SQLException if unable to execute SQL
	public Set<String> getTables(Connection db) throws SQLException {
		Set<String> tables = new HashSet<>();
		String[] types = { "TABLE" };

		// create result set and close when done
		// database connection will be closed elsewhere
		try (ResultSet results = db.getMetaData().getTables(null, null, null, types)) {
			while (results.next()) {
				tables.add(results.getString("TABLE_NAME"));
			}
		}

		return tables;
	}

	/// Opens a database connection, executes a simple statement, and closes the
	/// database connection.
	///
	/// @return `true` if all operations successful
	public boolean testConnection() {
		boolean okay = false;

		// open database connection and close when done
		try (Connection db = getConnection();) {
			System.out.println("Finding tables...");
			Set<String> tables = getTables(db);

			if (tables != null) {
				System.out.print("Found " + tables.size() + " tables: ");
				System.out.println(tables);
				okay = true;
			}
		}
		catch (SQLException e) {
			System.err.println(e.getMessage());
		}

		return okay;
	}

	/// Tests whether database is accessible. If you see the message "Connection
	/// to database established." and the tables within your database, then your
	/// setup is correct.
	///
	/// @param args optional name of a database file in
	///   `src/main/resources/jdbc` to use instead of `faculty.db`
	public static void main(String[] args) {
		try {
			Path base = Path.of("src", "main", "resources", "jdbc");
			Path file = base.resolve("faculty.db");

			// check for other database file in command-line arguments
			if (args.length > 0) {
				file = base.resolve(args[0]);
			}

			System.out.println("Loading " + file + " ...");

			SQLiteConnector test = new SQLiteConnector(file);
			System.out.println("Connecting to " + test.uri);

			if (test.testConnection()) {
				System.out.println("Connection to database established.");
			}
			else {
				System.err.println("Unable to connect properly to database.");
			}
		}
		catch (Exception e) {
			System.err.println("Unable to connect properly to database.");
			System.err.println(e.getMessage());
		}
	}
}
