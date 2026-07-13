package framework.excecption;

public class DuplicateUrlMappingException extends RuntimeException {
    public DuplicateUrlMappingException(String url, String httpMethod) {
        super("Mapping en double détecté : l'URL '" + url + "' avec la méthode HTTP '" 
              + httpMethod + "' est déjà associée à une autre méthode.");
    }
}
