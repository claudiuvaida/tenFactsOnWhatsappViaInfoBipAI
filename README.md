Romanian Fact Agent (LangChain4j + Gemini + Infobip) 🇷🇴

This project is an On-Demand AI Agent built in Java (JDK 17+) that generates funny and authentic facts about Romania using the Google Gemini LLM, visualizes them into a custom-styled JPG image, uploads the image via FTP, and delivers the content via WhatsApp using the Infobip API.

Prerequisites

Before running the application, you must have the following configured:

    Java JDK (17 or higher): Installed and configured on your system (e.g., using SDKMAN!).

    Maven: Installed to manage project dependencies.

    IntelliJ IDEA or similar IDE: For development and running.

    A Verified Infobip Account: With an active WhatsApp Sender Number.

    FTP/cPanel Access: Credentials and absolute path for your ftp connection.

Project Setup and Configuration

Step 1: Clone the Repository & Configure Dependencies

    Clone this repository to your local machine.

    Ensure your pom.xml is synchronized (contains LangChain4j, Apache Commons Net, and Infobip SDK).

    Create the configuration file: src/main/resources/config.properties.

Step 2: Obtain API Keys and Credentials

You need four sets of sensitive credentials. Do not hardcode these in your Java files.

A. Gemini API Key

This key grants access to the Google LLM.

    Source: Go to Google AI Studio at https://aistudio.google.com/apikey.

    Action: Click "Create API key" and copy the resulting string (AIza...).

    Variable: Paste this value into the config.properties file under gemini.api.key.

B. Infobip WhatsApp Credentials

These credentials are required to send the message via the WhatsApp Business API.

    Source: Log into your Infobip Portal.

    API Key: Navigate to Developer Tools → API Keys and generate/copy a key with the whatsapp:message:send scope.

    Base URL: Copy your unique API cluster URL (e.g., https://xknp1e.api.infobip.com).

Variable Name	Infobip Value
infobip.api.key	Your generated API Key (f60aaac...)
infobip.base.url	Your cluster URL (https://...api.infobip.com)
whatsapp.sender.number	Your verified Infobip phone number (447860088970)

Step 3: Configure config.properties (Mandatory File)

Fill in the config.properties file (src/main/resources/config.properties) with your specific values:
Properties

# --- GEMINI AI ---

gemini.api.key=YOUR_GEMINI_API_KEY_HERE

gemini.llm.model=gemini-2.5-flash


# --- INFOBIP & WHATSAPP ---

infobip.api.key=YOUR_INFOBIP_API_KEY_HERE

infobip.base.url=https://YOUR_CLUSTER.api.infobip.com

whatsapp.sender.number=YOUR_INFOBIP_SENDER_NUMBER0

whatsapp.recipient.number=RECIPIENT_WHATSAPP_NUMBER


# --- FTP (WordPress Hosting) ---

ftp.host=YOUR_FTP_ADDRESS

ftp.port=YOUR_FTP_PORT

ftp.user=YOUR_FTP_USER

ftp.pass=YOUR_FTP_PASSWORD

ftp.root.path=/home/ecostar2/public_html/

site.base.url=YOUR_ADDRESS_FROM_SITE_WHERE_THE_UPLOAD_WAS_MADE


Execution Flow & Troubleshooting

Project Flow

    AI Generation: App.java initializes the FactAgent (using gemini.api.key and gemini-2.5-flash). The agent executes a request to generate 10 Romanian facts.

    Image Creation: ImageGenerator creates a local .jpg file using custom styling, color formatting, and dynamic wrapping for optimal mobile display.

    File Upload: FileUploaderService connects via FTP (Port 21) using the credentials in config.properties, creates the wp-content/uploads/YYYY/MM directory structure, and uploads the .jpg.

    WhatsApp Delivery: WhatsappService constructs the final JSON payload with the template name (daily_funny_fact_new) and the public URL of the uploaded image. The message is sent to Infobip.

Final Troubleshooting (If Message Fails)

Your code is now complete and correct. If the message fails, check these final steps:

    Error 401 (Unauthorized): API Key Issue. Verify the value of infobip.api.key is exactly correct and that the key has the whatsapp:message:send scope.

    Error 404 (File Not Found): Web Server Issue. The file is not being served. Check your cPanel File Manager permissions: the folder must be set to 755, and the .jpg file must be set to 644.

    Error 7010 (No Session/Template Error): Policy Issue. This means the approved template's name and/or content structure do not match the JSON payload. Ensure your template is Approved in the Infobip portal and designed with an Image Media Header component.

To run the application, simply execute the main method in App.java.