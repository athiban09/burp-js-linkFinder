import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;

public class FirstExtension implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("FirstExtension");
        api.logging().logToOutput("Extension started");

        FirstHttpHandler handler = new FirstHttpHandler(api);
        api.http().registerHttpHandler(handler);

    }

}
