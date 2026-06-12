package co.istad.productapisimpledemo.advisor;

// this exception used when our resource is already exist
public class ResourceAlreadyExistException extends RuntimeException{
    public ResourceAlreadyExistException (String message){
        super(message);

    }
}
