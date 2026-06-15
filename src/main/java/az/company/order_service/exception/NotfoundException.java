package az.company.order_service.exception;

public class NotfoundException extends RuntimeException{
    public NotfoundException(String message){
        super(message);
    }
}
