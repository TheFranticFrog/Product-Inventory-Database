import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InventoryDatabase {
    //class var for db conn
    private static final String DATABASE_URL = "jdbc:sqlite:inventory.db";

    //main
    public static void main(String[] args){
        System.out.println("Welcome to the Product Inventory Program");
        System.out.println();

        //try catch to handle db op
        try(Connection connection = DriverManager.getConnection(DATABASE_URL)){
            System.out.println("Database connection successful :)");
            System.out.println();

            //execute db ops
            displayAllProducts(connection);

            displayLowStockProducts(connection, 10);

            //update some products
            System.out.println("Purchasing more products");
            updateProductQuantity(connection, 4,12);
            updateProductQuantity(connection, 10,3);

            //disp updated inventory
            System.out.println("Updated inventory:");
            displayAllProducts(connection);


        }catch(SQLException e){
            System.out.println("Database error: " +e.getMessage());
        }
    }

    //database op methods
    //method to disp all products
    public static void displayAllProducts(Connection connection) throws SQLException{
        String sql = "SELECT * FROM Products";

        try(PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){

            System.out.println("All Products");
            while (resultSet.next()){
                displayProduct(resultSet);
            }

            System.out.println();
        }


    }

    //Method to display low stock products
    public static void displayLowStockProducts(Connection connection, int threshold) throws SQLException{
        String sql = "SELECT * FROM Products" +
                " WHERE Quantity < ?";
        try(PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, threshold);

            try(ResultSet resultSet = statement.executeQuery()){
                System.out.println();
                System.out.println("Low Stock Products");

                while (resultSet.next()){
                    displayProduct(resultSet);
                }
                System.out.println();
            }
        }

    }

    //method to update quantity of a product
    public static void updateProductQuantity(Connection connection, int productId, int quantity) throws SQLException{
        String sql = "UPDATE Products SET Quantity = ? WHERE ProductID = ?";

        try(PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, quantity);
            statement.setInt(2, productId);

            int rowsUpdated = statement.executeUpdate();

            if(rowsUpdated>0){
                System.out.println("Updated "+productId+" to quantity "+quantity);
            }else
                System.out.println("Error, probably no product ID found for "+productId);
        }
    }


    //helper method to disp prod
    public static void displayProduct(ResultSet resultSet) throws  SQLException{
        //ingest result set as vars
        int productId = resultSet.getInt("ProductID");
        String productName = resultSet.getString("ProductName");
        String category = resultSet.getString("Category");
        double price = resultSet.getDouble("Price");
        int quantity = resultSet.getInt("Quantity");

        //format print result
        System.out.printf(
                "%d | %s | %s | $%.2f | Quantity: %d%n",
                productId,
                productName,
                category,
                price,
                quantity
        );
    }

}
