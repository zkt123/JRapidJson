package test;

import com.github.jrapidjson.*;

public class DebugTest {
    public static void main(String[] args) {
        // Test enum schema compilation
        String schemaJson = "{\"enum\":[\"red\",\"green\",\"blue\"]}";
        System.out.println("Schema JSON: " + schemaJson);
        
        Document schemaDoc = new Document();
        schemaDoc.parse(schemaJson);
        System.out.println("Schema parsed, has error: " + schemaDoc.hasParseError());
        System.out.println("Schema type: " + schemaDoc.getType());
        System.out.println("Schema isObject: " + schemaDoc.isObject());
        
        Value enumArray = schemaDoc.get("enum");
        System.out.println("enum isNull: " + enumArray.isNull());
        System.out.println("enum isArray: " + enumArray.isArray());
        System.out.println("enum size: " + enumArray.getSize());
        
        if (enumArray.isArray()) {
            for (int i = 0; i < enumArray.getSize(); i++) {
                Value v = enumArray.get(i);
                System.out.println("  enum[" + i + "]: type=" + v.getType() + ", value=" + v.getString());
            }
        }
        
        // Test value to validate
        Document testValue = new Document();
        testValue.parse("\"red\"");
        System.out.println("\nTest value parsed, has error: " + testValue.hasParseError());
        System.out.println("Test value type: " + testValue.getType());
        System.out.println("Test value: " + testValue.getString());
        
        // Check equality
        if (enumArray.isArray() && enumArray.getSize() > 0) {
            Value enumFirst = enumArray.get(0);
            System.out.println("\nEnum first value: " + enumFirst.getString());
            System.out.println("Test value: " + testValue.getString());
            System.out.println("Are they equal? " + testValue.equals(enumFirst));
            System.out.println("testValue.stringVal == enumFirst.stringVal? " + 
                (testValue.getString() != null && testValue.getString().equals(enumFirst.getString())));
        }
        
        // Now test SchemaDocument and SchemaValidator
        System.out.println("\n--- Testing SchemaDocument ---");
        SchemaDocument sd = new SchemaDocument(schemaJson);
        SchemaValidator validator = new SchemaValidator(sd);
        
        boolean result = validator.validate(testValue);
        System.out.println("Validation result: " + result);
        System.out.println("Errors: " + validator.getErrors());
    }
}
