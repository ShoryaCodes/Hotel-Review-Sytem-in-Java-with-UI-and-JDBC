import java.sql.*;
import java.util.ArrayList;

public class HotelService {

    // Fetch all hotels
    public ArrayList<String[]> getHotels() throws SQLException {
        ArrayList<String[]> list = new ArrayList<>();
        Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hotel_review", 
            "root", 
            "ADTgjmpw1@"
        );

        // This query calculates average rating for each hotel
        String sql = """
            SELECT h.id, h.name, h.location, h.description,
                IFNULL(ROUND(AVG(r.rating), 1), -1) AS avg_rating
            FROM hotels h
            LEFT JOIN reviews r ON h.id = r.hotel_id
            GROUP BY h.id, h.name, h.location, h.description
            ORDER BY h.id ASC;
            """;

        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            String avgRating;
            double rating = rs.getDouble("avg_rating");
            if (rating == -1) {
                avgRating = "No reviews yet";
            } else {
                avgRating = rating + " / 5 ⭐";
            }

            list.add(new String[] {
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("location"),
                rs.getString("description"),
                avgRating
            });
        }

        con.close();
        return list;
    }

    // Add a new review
    public void addReview(int hotelId, String userName, int rating, String comment) throws SQLException {
        Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hotel_review", 
            "root", 
            "ADTgjmpw1@"
        );

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO reviews (hotel_id, user_name, rating, comment) VALUES (?, ?, ?, ?)"
        );
        ps.setInt(1, hotelId);
        ps.setString(2, userName);
        ps.setInt(3, rating);
        ps.setString(4, comment);
        ps.executeUpdate();
        con.close();
    }

    // Get all reviews for one hotel
    public ResultSet getReviews(int hotelId) throws SQLException {
        Connection con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/hotel_review", 
            "root", 
            "ADTgjmpw1@"
        );

        PreparedStatement ps = con.prepareStatement("SELECT * FROM reviews WHERE hotel_id=?");
        ps.setInt(1, hotelId);
        return ps.executeQuery();
    }

    // Test run (optional)
    public static void main(String[] args) {
        try {
            HotelService hs = new HotelService();
            ArrayList<String[]> hotels = hs.getHotels();
            for (String[] h : hotels) {
                System.out.println(h[0] + " | " + h[1] + " | " + h[2] + " | " + h[3]);
            }
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}
