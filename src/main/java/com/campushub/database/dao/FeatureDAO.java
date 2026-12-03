
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Feature;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeatureDAO {

    private Feature mapFeature(ResultSet result) throws SQLException {

        return new Feature(
                result.getInt("feature_id"),
                result.getString("feature_name")
        );
    }

    public int addFeature(String featureName) throws SQLException {

        String sql = "INSERT INTO features (feature_name) VALUES (?)";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, featureName);
            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return -1;
    }

    //get feature by...
    public Feature getFeatureById(int featureId) throws SQLException {

        String sql = "SELECT * FROM features WHERE feature_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, featureId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapFeature(result);
                }
            }
        }

        return null;
    }

    public Feature getFeatureByName(String featureName) throws SQLException {

        String sql = "SELECT * FROM features WHERE feature_name = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, featureName);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapFeature(result);
                }
            }
        }

        return null;
    }

    public List<Feature> getAllFeatures() throws SQLException {

        List<Feature> features = new ArrayList<>();

        String sql = "SELECT * FROM features ORDER BY feature_id";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                features.add(mapFeature(result));
            }
        }

        return features;
    }


    public boolean updateFeature(int featureId, String featureName)
            throws SQLException {

        String sql = """
                UPDATE features
                SET feature_name = ?
                WHERE feature_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, featureName);
            statement.setInt(2, featureId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteFeature(int featureId) throws SQLException {

        String sql = "DELETE FROM features WHERE feature_id = ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, featureId);

            return statement.executeUpdate() > 0;
        }
    }

}
