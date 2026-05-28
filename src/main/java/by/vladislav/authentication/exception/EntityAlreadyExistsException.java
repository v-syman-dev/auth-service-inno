package by.vladislav.authentication.exception;

public class EntityAlreadyExistsException extends RuntimeException {
  public EntityAlreadyExistsException(long id) {
    super("Entity with id: " + id + " already exists");
  }

  public EntityAlreadyExistsException(String name) {
    super("Entity with name: " + name + " already exists");
  }

  public EntityAlreadyExistsException(String entityName, String fieldName, Object fieldValue) {
    super(entityName + " with " + fieldName + ": " + fieldValue + " already exists");
  }
}
