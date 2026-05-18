import burp.api.montoya.http.handler.*;
import burp.api.montoya.MontoyaApi;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FirstHttpHandler implements HttpHandler {
    public Set<String> set = new LinkedHashSet<>();
    private final MontoyaApi api;
    private static final List<String> ExcludeList = Arrays.asList("jquery","google-analytics","gpt.js","bootstrap.js","react.js","vue.js");
    JPanel panel = new JPanel(new BorderLayout());
    JTextArea testArea = new JTextArea();

    public FirstHttpHandler(MontoyaApi api){
        this.api = api;
        exportUI();
    }

    private void exportUI() {

        JButton exportButton = new JButton("Export URLs");
        JScrollPane scrollPane = new JScrollPane(testArea);
        testArea.setLineWrap(true);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        topPanel.add(exportButton);
        panel.add(topPanel,BorderLayout.NORTH);
        panel.add(scrollPane,BorderLayout.CENTER);
        testArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        exportButton.addActionListener(e -> SwingUtilities.invokeLater(this::exportFile));

        api.userInterface().registerSuiteTab("Export Logs",panel);

    }

    @Override
    public RequestToBeSentAction handleHttpRequestToBeSent(HttpRequestToBeSent requestToBeSent) {
                return RequestToBeSentAction.continueWith(requestToBeSent);

    }

    @Override
    public ResponseReceivedAction handleHttpResponseReceived(HttpResponseReceived responseReceived) {
        String url = responseReceived.initiatingRequest().url();

        boolean inScope = api.scope().isInScope(url);

        if(inScope){


//        api.logging().logToOutput(set.size());
        boolean excluded = false;
        if(url.endsWith(".js")){
            for(String exclude : ExcludeList) {
                if(url.contains(exclude)){
                    excluded = true;
                    break;
                }
            }
        }
        if(!excluded){
//            boolean added = set.add("Js path  -  " + url);
//            if(added){
//               api.logging().logToOutput("Url : - "+ url);
//                 Timer time = new Timer(50,e ->
//                     testArea.append("\n" + "Url Path - " + url);
//                 );
//                 time.setRepeats(false);
//                 time.start();
                String body = responseReceived.bodyToString();

                String regex = """
    (?:"|')
    (
      ((?:[a-zA-Z]{1,10}://|//)
      [^"'/]{1,}\\.
      [a-zA-Z]{2,}[^"']{0,})

      |

      ((?:/|\\.\\./|\\./)
      [^"'><,;| *()$^/\\\\\\[\\]]
      [^"'><,;|()]{1,})

      |

      ([a-zA-Z0-9_\\-/]{1,}/
      [a-zA-Z0-9_\\-/]{1,}
      \\.(?:[a-zA-Z]{1,4}|action)
      (?:[\\?|/][^"|']{0,}|))

      |

      ([a-zA-Z0-9_\\-]{1,}
      \\.(?:php|asp|aspx|jsp|json|
      action|html|js|txt|xml)
      (?:\\?[^"|']{0,}|))
    )
    (?:"|')
    """;

                Pattern pattern = Pattern.compile(
                        regex,
                        Pattern.MULTILINE | Pattern.COMMENTS
                );
                Matcher match = pattern.matcher(body);

                while(match.find()){
                    boolean added2 = set.add( match.group());
                    if(added2){
//                      api.logging().logToOutput("Found : - " + match.group());
//                        Timer time = new Timer(50,e ->
                        testArea.append( match.group() +"\n");
//                        );
//                        time.setRepeats(false);
//                        time.start();
                    }
                }

            }
        }

        return ResponseReceivedAction.continueWith(responseReceived);
    }

    private void exportFile() {

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("export log");
        fileChooser.setSelectedFile(new File("js_URL.txt"));

        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileT0Save = fileChooser.getSelectedFile();

            try {
                Files.write(fileT0Save.toPath(), set);
                api.logging().logToOutput("exported Successfully");
            } catch (IOException e) {
                api.logging().logToError("error occurred while saving " + e.getMessage());
                throw new RuntimeException(e);
            }
        }

//    }

    }
}
