import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class TempMongoInspect {
  public static void main(String[] args) {
    try (var client = MongoClients.create("mongodb://localhost:27017")) {
      MongoDatabase db = client.getDatabase("college_predictor");
      MongoCollection<Document> coll = db.getCollection("colleges");
      System.out.println("count=" + coll.countDocuments());
      System.out.println("Non-numeric closingRank documents:");
      coll.find(new Document("closingRank", new Document("$type", "string"))).limit(50)
          .forEach(doc -> System.out.println(doc.toJson()));
      System.out.println("Non-numeric openingRank documents:");
      coll.find(new Document("openingRank", new Document("$type", "string"))).limit(50)
          .forEach(doc -> System.out.println(doc.toJson()));
    } catch (Exception e) {
      e.printStackTrace();
      System.exit(1);
    }
  }
}
