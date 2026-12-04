package com.veracode.verademo.commands;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.net.URLEncoder;
import java.util.Objects;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

public class RemoveAccountCommand implements BlabberCommand {
	private static final Logger logger = LogManager.getLogger("VeraDemo:RemoveAccountCommand");

	private Connection connect;

	public RemoveAccountCommand(Connection connect, String username) {
		super();
		this.connect = connect;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.veracode.verademo.commands.Command#execute()
	 */
	@Override
	public void execute(String blabberUsername) {
		String sqlQuery = "DELETE FROM listeners WHERE blabber=? OR listener=?;";
		logger.info(sqlQuery);
		PreparedStatement action;
		try {
			action = connect.prepareStatement(sqlQuery);

			action.setString(1, blabberUsername);
			action.setString(2, blabberUsername);
			action.execute();

			sqlQuery = "SELECT blab_name FROM users WHERE username = ?";
			try (PreparedStatement sqlStatement = connect.prepareStatement(sqlQuery)) {
				try {
					String safeUsername = URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8");
					logger.info("SELECT blab_name FROM users WHERE username = " + safeUsername);
				} catch (java.io.UnsupportedEncodingException e) {
					logger.info("SELECT blab_name FROM users WHERE username = [encoded]");
				}
				sqlStatement.setString(1, blabberUsername);
				try (ResultSet result = sqlStatement.executeQuery()) {
					result.next();

					/* START EXAMPLE VULNERABILITY */
					String event = "Removed account for blabber " + result.getString(1);
					sqlQuery = "INSERT INTO users_history (blabber, event) VALUES (?, ?)";
					try {
						String safeUsername2 = URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8");
						String safeEvent = URLEncoder.encode(Objects.toString(event, ""), "UTF-8");
						logger.info("INSERT INTO users_history (blabber, event) VALUES (" + safeUsername2 + ", " + safeEvent + ")");
					} catch (java.io.UnsupportedEncodingException e) {
						logger.info("INSERT INTO users_history (blabber, event) VALUES ([encoded], [encoded])");
					}
					try (PreparedStatement insertStatement = connect.prepareStatement(sqlQuery)) {
						insertStatement.setString(1, blabberUsername);
						insertStatement.setString(2, event);
						insertStatement.execute();
					}

					sqlQuery = "DELETE FROM users WHERE username = ?";
					try {
						String safeUsername3 = URLEncoder.encode(Objects.toString(blabberUsername, ""), "UTF-8");
						logger.info("DELETE FROM users WHERE username = " + safeUsername3);
					} catch (java.io.UnsupportedEncodingException e) {
						logger.info("DELETE FROM users WHERE username = [encoded]");
					}
					try (PreparedStatement deleteStatement = connect.prepareStatement(sqlQuery)) {
						deleteStatement.setString(1, blabberUsername);
						deleteStatement.execute();
					}
					/* END EXAMPLE VULNERABILITY */
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
