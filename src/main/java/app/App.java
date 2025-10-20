package app;

import java.io.File;

import app.flow.FactAgent;
import app.flow.FileUploaderService;
import app.flow.ImageGenerator;
import app.flow.WhatsappService;
import app.resources.ConfigLoader;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;


public class App {

    // Declarați ConfigLoader
    private final ConfigLoader config;

    public App() {
        // Initializați ConfigLoader în constructor
        this.config = new ConfigLoader();
//        asdsaddsa
    }

    public static void main(String[] args) {
        System.out.println("--- AI Fact Agent Starting ---");
        try {
            new App().runSingleTask();
            System.out.println("--- AI Fact Agent FINISHED successfully ---");
            System.exit(0); // Explicitly exit after success

        } catch (Exception e) {
            System.err.println("❌ FATAL ERROR: Application failed to complete the task.");
            e.printStackTrace();
            System.exit(1); // Exit with error code
        }
    }

    /** Executes the full workflow: AI -> Image -> Upload -> WhatsApp. */
    public void runSingleTask() throws Exception {

        // --- Citirea proprietatilor ---
        final String GEMINI_API_KEY = config.getProperty("gemini.api.key");
        final String GEMINI_LLM_MODEL = config.getProperty("gemini.llm.model");
        final String INFOBIP_API_KEY = config.getProperty("infobip.api.key");
        final String INFOBIP_BASE_URL = config.getProperty("infobip.base.url");
        final String WHATSAPP_SENDER_NUMBER = config.getProperty("whatsapp.sender.number");
        final String WHATSAPP_RECIPIENT_NUMBER = config.getProperty("whatsapp.recipient.number"); // Noul nume

        final String FTP_HOST = config.getProperty("ftp.host");
        final String FTP_USER = config.getProperty("ftp.user");
        final String FTP_PASS = config.getProperty("ftp.pass");
        final int FTP_PORT = Integer.parseInt(config.getProperty("ftp.port"));
        final String ROOT_PATH = config.getProperty("ftp.root.path");
        final String SITE_BASE_URL = config.getProperty("site.base.url");

        // --- 1. INITIALIZATION ---
        if (GEMINI_API_KEY == null) throw new IllegalArgumentException("GEMINI_API_KEY missing.");

        ChatModel model = GoogleAiGeminiChatModel.builder()
                .apiKey(GEMINI_API_KEY)
                .modelName(GEMINI_LLM_MODEL)
                .build();

        FactAgent factAgent = AiServices.builder(FactAgent.class)
                .chatModel(model)
                .build();

        // --- 2. AI & CONTENT GENERATION ---
        FactAgent.FactList result = factAgent.generateAndTranslateFacts();
        System.out.println("✅ Facts generated and translated by Gemini.");

        String formattedText = createFormattedText(result);

        // --- 3. FILE I/O & UPLOAD ---
        String filename = "daily_fact_" + System.currentTimeMillis() + ".jpg";
        File imageFile = ImageGenerator.generateJpg(formattedText, filename);
        System.out.println("✅ Image file created locally.");

        FileUploaderService uploader = new FileUploaderService(
                FTP_HOST, FTP_USER, FTP_PASS,
                FTP_PORT, ROOT_PATH, SITE_BASE_URL // Uses the new FTP_PORT variable
        );

        String hostedUrl = uploader.uploadFileAndGetUrl(imageFile);
        System.out.println("✅ File uploaded to: " + hostedUrl);

        // --- 4. WHATSAPP DELIVERY ---
        WhatsappService sender = new WhatsappService(
                INFOBIP_API_KEY, INFOBIP_BASE_URL, WHATSAPP_SENDER_NUMBER
        );
        sender.sendImageMessage(hostedUrl, WHATSAPP_RECIPIENT_NUMBER);

        // Clean up local file (optional)
        if (imageFile.delete()) {
            System.out.println("🧹 Cleaned up local file: " + filename);
        }
    }

    // Helper function to format the output string
    // Helper function to format the output string
    private String createFormattedText(FactAgent.FactList result) {
        StringBuilder sb = new StringBuilder("CURIOZITATEA ZILEI – FAZE ȘI INFORMAȚII AMUZANTE\n\n");

        // Ensure result and its list are not null before iterating
        if (result == null || result.curiozitati == null) {
            return "CURIOZITATEA ZILEI – FAZE ȘI INFORMAȚII AMUZANTE\n\n(Nu au fost generate curiozități..)";
        }

        // Accessing the Fact via FactAgent.Fact
        for (int i = 0; i < result.curiozitati.size(); i++) {
            // Access the Fact via FactAgent.Fact
            FactAgent.Fact fact = result.curiozitati.get(i);

            // Note: Your original print logic requires the FactAgent interface to be visible,
            // which it is, since you are calling FactAgent.FactList here.

            sb.append(String.format("Faptă/Lucru Adevărat %d:\n", i + 1));
            sb.append(String.format("%s\n", fact.curiozitate));
            sb.append("\n"); // Add an extra newline for better visual separation between facts
        }
        return sb.toString();
    }
}