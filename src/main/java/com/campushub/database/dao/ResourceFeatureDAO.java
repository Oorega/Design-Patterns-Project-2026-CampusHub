
package com.campushub.database.dao;

import com.campushub.database.DatabaseConnection;
import com.campushub.database.model.Feature;
import com.campushub.database.model.ResourceFeature;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResourceFeatureDAO {

    public boolean addFeatureToResource(int resourceId, int featureId)
            throws SQLException {

        String sql = """
                INSERT INTO resource_features (resource_id, feature_id)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setInt(2, featureId);

            return statement.executeUpdate() > 0;
        }
    }


    public boolean removeFeatureFromResource(int resourceId, int featureId)
            throws SQLException {

        String sql = """
                DELETE FROM resource_features
                WHERE resource_id = ? AND feature_id = ?
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);
            statement.setInt(2, featureId);

            return statement.executeUpdate() > 0;
        }
    }


    //get feature resource
    public List<ResourceFeature> getResourceFeatures(int resourceId)
            throws SQLException {

        List<ResourceFeature> features = new ArrayList<>();

        String sql = """
                SELECT * FROM resource_features
                WHERE resource_id = ?
                ORDER BY feature_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    features.add(new ResourceFeature(
                            result.getInt("resource_id"),
                            result.getInt("feature_id")
                    ));
                }
            }
        }

        return features;
    }

    public List<Feature> getFeaturesByResource(int resourceId)
            throws SQLException {

        List<Feature> features = new ArrayList<>();

        String sql = """
                SELECT f.feature_id, f.feature_name
                FROM features f
                JOIN resource_features rf
                    ON f.feature_id = rf.feature_id
                WHERE rf.resource_id = ?
                ORDER BY f.feature_name
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, resourceId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    features.add(new Feature(
                            result.getInt("feature_id"),
                            result.getString("feature_name")
                    ));
                }
            }
        }

        return features;
    }

    public List<Integer> getResourcesByFeature(int featureId)
            throws SQLException {

        List<Integer> resourceIds = new ArrayList<>();

        String sql = """
                SELECT resource_id FROM resource_features
                WHERE feature_id = ?
                ORDER BY resource_id
                """;

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, featureId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    resourceIds.add(result.getInt("resource_id"));
                }
            }
        }

        return resourceIds;
    }
}
