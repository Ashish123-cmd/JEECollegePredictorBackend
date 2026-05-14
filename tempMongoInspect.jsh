import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

var client = MongoClients.create("mongodb://localhost:27017");
var db = client.getDatabase("test");
var coll = db.getCollection("colleges");
System.out.println("Collection count: " + coll.countDocuments());
var iter = coll.find().limit(10).iterator();
while (iter.hasNext()) {
  System.out.println(iter.next().toJson());
}
client.close();
