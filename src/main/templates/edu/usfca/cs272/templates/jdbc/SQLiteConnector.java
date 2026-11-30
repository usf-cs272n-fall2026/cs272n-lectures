package edu.usfca.cs272.templates.jdbc;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class SQLiteConnector {
	public final String uri;

	public SQLiteConnector(Path path) throws FileNotFoundException {
		if (!Files.isReadable(path)) {
			throw new FileNotFoundException(path.toString());
		}

		uri = null; // TODO
	}

	public Connection getConnection() throws SQLException {
		return null; // TODO
	}

	public Set<String> getTables(Connection db) throws SQLException {
		Set<String> tables = new HashSet<>();

		// TODO

		return tables;
	}

	public boolean testConnection() {
		boolean okay = false;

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

	public static void main(String[] args) {
		try {
			Path base = Path.of("src", "main", "resources", "jdbc");
			Path file = base.resolve("faculty.db");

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
