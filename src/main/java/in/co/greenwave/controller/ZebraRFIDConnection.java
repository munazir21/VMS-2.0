package in.co.greenwave.controller;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.Socket;
import java.net.URL;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.SessionScoped;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.view.Location;
import javax.management.MBeanServer;

import org.apache.poi.ss.usermodel.charts.LegendPosition;
import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.line.LineChartDataSet;
import org.primefaces.model.charts.line.LineChartModel;
import org.primefaces.model.charts.optionconfig.legend.Legend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mot.rfid.api3.ANTENNA_EVENT_TYPE;
import com.mot.rfid.api3.AntennaInfo;
import com.mot.rfid.api3.Antennas;
import com.mot.rfid.api3.GPO_PORT_STATE;
import com.mot.rfid.api3.InvalidUsageException;
import com.mot.rfid.api3.LED_COLOR;
import com.mot.rfid.api3.LedInfo;
import com.mot.rfid.api3.LoginInfo;
import com.mot.rfid.api3.OperationFailureException;
import com.mot.rfid.api3.READER_TYPE;
import com.mot.rfid.api3.RFIDReader;
import com.mot.rfid.api3.ReaderCapabilities;
import com.mot.rfid.api3.ReaderInfo;
import com.mot.rfid.api3.ReaderManagement;
import com.mot.rfid.api3.RfidEventsListener;
import com.mot.rfid.api3.RfidReadEvents;
import com.mot.rfid.api3.RfidStatusEvents;
import com.mot.rfid.api3.SECURE_MODE;
import com.mot.rfid.api3.SystemInfo;
import com.mot.rfid.api3.TagData;
import com.mot.rfid.api3.TagStorageSettings;
import com.mot.rfid.api3.TriggerInfo;

import in.co.greenwave.dao.TagRegisterDao;
import in.co.greenwave.model.DeallocationApiModel;
import in.co.greenwave.model.GateApiModel;
import in.co.greenwave.model.GateApiModel.MultiMaterialDetail;
import in.co.greenwave.model.PathInfoModel;
import in.co.greenwave.model.PlantModel;
import in.co.greenwave.model.VehicleDataModel;
import in.co.greenwave.service.CardAllocationService;
import in.co.greenwave.service.PathInfoService;
import in.co.greenwave.service.TagRegisterService;
import in.co.greenwave.utility.CardStatusModel;
import in.co.greenwave.utility.PropertyLoader;
import in.co.greenwave.utility.ReaderManager;

@ManagedBean(name = "ZebraRFID")
@ViewScoped

//@ApplicationScoped //⚠️ NEVER manage hardware connections inside a ViewScoped bean

public class ZebraRFIDConnection implements RfidEventsListener  {
  
	
	/*
	 * public enum ReaderStatus { IDLE, CONNECTING, CONNECTED, FAILED }
	 */

	// till now there is no use of this /
	/*
	 * @ManagedProperty("#{rfidReaderManager}") private RFIDReaderManager
	 * readerManager;
	 */

	/**
	 * 
	 */
	private VehicleDataModel vehicleData = new VehicleDataModel();
	private CardAllocationService cardService = new CardAllocationService();
	private GateApiModel apiResponse;
	private PathInfoService pathservice = new PathInfoService();
	private List<PlantModel> plantList;
	private List<PathInfoModel> allPathInfo;
	private String selectedPath;
	private boolean apiResponseFetched = false;
	private boolean enableDriverInput = false;
	// private Mat

	private String sapClientNo = PropertyLoader.get("sap.client.no");
	private String sapUserId = PropertyLoader.get("sap.user.id");
	private String sapUserPass = PropertyLoader.get("sap.user.password");
	private String sapApiEntry = PropertyLoader.get("sap.entry.api");
	private String sapApiEntryExist = PropertyLoader.get("sap.exit.api");
	private TagRegisterService tagService = new TagRegisterService();

	ANTENNA_EVENT_TYPE s;

	private boolean cardNotRegistered = false;

	public boolean isCardNotRegistered() {
		return cardNotRegistered;
	}

	public void setCardNotRegistered(boolean cardNotRegistered) {
		this.cardNotRegistered = cardNotRegistered;
	}

	private List<CardStatusModel> cardStatusList;

	public List<CardStatusModel> getCardStatusList() {
		return cardStatusList;
	}

	public String getSelectedPath() {
		return selectedPath;
	}

	public void setSelectedPath(String selectedPath) {
		this.selectedPath = selectedPath;
	}

	private String readerIp = PropertyLoader.get("rfid.reader.ip");
	// private boolean connected = false;

	/*
	 * ========================= THREAD / PING =========================
	 */
	private ScheduledExecutorService pingScheduler;
	private volatile boolean keepPinging = false;

	/*
	 * ========================= UI STATE FLAGS =========================
	 */
	private boolean showVehicleForm = false;

	/*
	 * ========================= RFID HARDWARE =========================
	 */
	private static RFIDReader reader;
	// private ReaderStatus status = ReaderStatus.IDLE;
	private String readerStatusMessage;
	private String cardNumber;

	private static boolean connected = false;
	private static boolean connectReader1;
	private boolean connectionStatus;
	private boolean startReadingdisable;
	int port = 5084;

	@ManagedProperty("#{readerManager}")
	private ReaderManager readerManager;
	private String tag;

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
	}

	public ReaderManager getReaderManager() {
		return readerManager;
	}

	public void setReaderManager(ReaderManager readerManager) {
		this.readerManager = readerManager;
	}

	public boolean isApiResponseFetched() {
		return apiResponseFetched;
	}

	public boolean isEnableDriverInput() {
		return enableDriverInput;
	}

	public void setEnableDriverInput(boolean enableDriverInput) {
		this.enableDriverInput = enableDriverInput;
	}

	public String getSelectPath() {
		return selectedPath;
	}

	public void setSelectPath(String selectPath) {
		this.selectedPath = selectPath;
	}

	public boolean isConnectReader1() {
		return connectReader1;
	}

	public void setConnectReader(boolean connectReader1) {
		this.connectReader1 = connectReader1;
	}

	public boolean isConnectionStatus() {
		return connectionStatus;
	}

	public void setConnectionStatus(boolean connectionStatus) {
		this.connectionStatus = connectionStatus;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public boolean connected() {
		return connected;
	}

	// ===== Getter & Setter =====
	public VehicleDataModel getVehicleData() {
		return vehicleData;
	}

	public void setVehicleData(VehicleDataModel vehicleData) {
		this.vehicleData = vehicleData;
	}

	public GateApiModel.MultiMaterialDetail getFirstMaterial() {
		if (apiResponse != null && apiResponse.getTJ_DELIVERY() != null && !apiResponse.getTJ_DELIVERY().isEmpty()) {
			return apiResponse.getTJ_DELIVERY().get(0);
		}
		return null;
	}

	private void stopContinuousPing() {
		keepPinging = false;

		if (pingScheduler != null && !pingScheduler.isShutdown()) {
			pingScheduler.shutdownNow();
		}

		System.out.println("stopContinuousPing---");
	}

	public GateApiModel getApiResponse() {
		return apiResponse;
	}

	public void setApiResponse(GateApiModel apiResponse) {
		this.apiResponse = apiResponse;
	}

	public boolean pingTest(String ip) {
		try {
			String cmd = System.getProperty("os.name").startsWith("Windows") ? "ping -n 1 " + ip : "ping -c 1 " + ip;

			Process p = Runtime.getRuntime().exec(cmd);
			int result = p.waitFor();

			return result == 0;

		} catch (Exception e) {
			return false;
		}
	}

	public List<PlantModel> getPlantList() {
		return plantList;
	}

	public void setPlantList(List<PlantModel> plantList) {
		this.plantList = plantList;
	}

	private void startContinuousPing() {

		stopContinuousPing();

		keepPinging = true;

		pingScheduler = Executors.newSingleThreadScheduledExecutor();

		pingScheduler.scheduleAtFixedRate(() -> {

			if (!keepPinging) {
				return;
			}

			boolean reachable = pingTest(readerIp);

			if (reachable) {
				// System.out.println("PING SUCCESS → " + readerIp + " ONLINE");
			} else {
				/// System.out.println("PING FAILED → " + readerIp + " OFFLINE");
			}

		}, 0, 1, TimeUnit.SECONDS); // repeat every 1 second
	}

	/*
	 * public void connectReader1() { reader = new RFIDReader("192.168.1.10", 5084,
	 * 0);
	 * 
	 * try {
	 * 
	 * reader.connect(); FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Connected",
	 * "RFID Reader Connected")); System.out.println("Reader connected"); } catch
	 * (Exception e) { FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Connection Failed",
	 * "Reader not connected!")); System.out.println("Reader not connected"); } }
	 * 
	 * public void disconnectReader1() { try { if (reader != null)
	 * reader.disconnect(); FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Disconnected",
	 * "RFID Reader Disconnected")); } catch (Exception e) { e.printStackTrace(); }
	 * }
	 */
	@PreDestroy
	public void cleanup() {
		System.out.println("predestroyer" + System.currentTimeMillis());
		try {
			System.out.println("View is being destroyed → Disconnecting reader...");
			// connected = true;
			if (reader != null && reader.isConnected()) {
				reader.disconnect();
				connected = false;
				System.out.println("Reader disconnected on page refresh.");
			}
			stopContinuousPing();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	@PostConstruct
	public void init() {
		System.out.println("View is being destroyed → Disconnecting reader. postCosntruct..");
		System.out.println("connectReader1     " + connectReader1);

		connectReader1 = false;
		plantList = cardService.getAllPlantCode();
		allPathInfo = pathservice.findAllPathInfo();

		List<PathInfoModel> pathsByEntryGate = pathservice.getPathsByEntryGate("MAIN_GATE");

		System.out.println("pathsByEntryGatepathsByEntryGate" + pathsByEntryGate);
		// connected = true;
		// System.out.println("plant code" + plantList);
	}

	// Method to get the single instance of the RFIDReader
	public void connection() {
		connected = true;
		connectReader1 = true;
	}

	private boolean isReachable(String ip, int port, int timeoutMs) {
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress(ip, port), timeoutMs);
			// System.out.println("ping status is ok-----");
			return true;
		} catch (IOException e) {
			return false;

		}
	}

	/*
	 * public void allocate() { System.out.println("Selected Path Name = " +
	 * selectedPath); System.out.println("apiResponse-------------------------" +
	 * apiResponse.getDRIVERNAME() + "    " + apiResponse.getGATESLIP() + "" +
	 * apiResponse.getVEHTYPE()); }
	 */
	public void allocate() {

		/*
		 * String userName = (String)
		 * FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
		 * .get("username"); System.out.println("userName"+userName);
		 */

		String lastTag = readerManager.getLastTag();
		System.out.println("lastTaglastTag" + lastTag);
		boolean active = tagService.isTagValid(lastTag);
		System.out.println("activeactive" + active);
		if (active) {

			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
					"Card Already Active", "This RFID card already has an assigned path"));

			return;
		}
		System.out.println("lastTaglastTag" + lastTag);
		String user = (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
				.get("LOGGED_USER");
		List<CardStatusModel> cardStatus = cardService.getCardStatus(lastTag);
		System.out.println("cardStatuscardStatus" + cardStatus.toString());
		System.out.println();
		try {

			if (apiResponse == null) {

				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Fetch vehicle details first"));

				return;
			}

			if (selectedPath == null || selectedPath.isEmpty()) {

				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Please select path"));
				return;
			}
			String rfidTag = lastTag;

			System.out.println("allocation card" + rfidTag);

			/*
			 * if (rfidTag == null || rfidTag.isEmpty()) { rfidTag = "MANUAL_TAG"; }
			 */

			if (rfidTag == null || rfidTag.isEmpty()) {

				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"RFID Missing", "Please scan RFID tag before allocation"));

				return;
			}
			String unit = "KG";

			if (apiResponse.getTJ_DELIVERY() != null && !apiResponse.getTJ_DELIVERY().isEmpty()) {

				unit = apiResponse.getTJ_DELIVERY().get(0).getMEINS();
			}

			// ⭐ GET PLANT CODE FROM UI MODEL
			String plantCode = vehicleData.getPlantCode();

			System.out.println("Plant Code = " + plantCode);

			boolean saved = cardService.allocateCard(apiResponse, rfidTag, selectedPath, unit,
					vehicleData.getPlantCode(), user);
			List<MultiMaterialDetail> materials = apiResponse.getTJ_DELIVERY();

			// save materials to DB
			cardService.saveMaterialDetails(apiResponse.getGATESLIP(), materials);
			if (saved) {

				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Card Allocated Successfully"));
				// ⭐ CLEAR FORM DATA
				vehicleData = new VehicleDataModel();
				selectedPath = null;
				apiResponse = null;
				apiResponseFetched = false;
				enableDriverInput = false;
				cardNumber = null;

			} else {

				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Allocation Failed"));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void startReading() {

		System.out.println("Start Reading clicked");
		startReadingdisable = false;
		if (reader == null || !reader.isConnected()) {

			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
					"Reader Not Connected", "Please connect RFID Reader first"));

			return;
		}

		try {

			// register listener
			reader.Events.addEventsListener(this);
			reader.Events.setTagReadEvent(true);

			// start inventory
			reader.Actions.Inventory.perform();

			System.out.println("RFID Inventory Started");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void readerConnect() {
		readerManager.connectReaderMamnager();
		connected = true;
		connectReader1 = true;
	}

	public void readerDisconnect() {
		readerManager.disconnectReader();
		connected = false;
		startReadingdisable = false;
		readerStatusMessage = null;
	}

	public void readerConnection1() throws InvalidUsageException, OperationFailureException {
		// reader.disconnect();
		System.out.println("sconnectReader----");

		try {

			// Start ping (as per your current logic)
			startContinuousPing();

			// (1) If already connected, show message and exit
			if (reader != null && reader.isConnected()) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
						"Already Connected", "RFID Reader is already connected"));
				return;
			}

			// (2) Check network reachability
			if (!isReachable(readerIp, port, 700)) {

				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Connection Failed", "RFID Reader not reachable in network"));

				System.out.println("Try to connect the reader");
				connected = false;
				return;
			}
			// (3) Create reader and connect
			reader = new RFIDReader(readerIp, port, 0);
			reader.connect();

			System.out.println("reader.connect()________________________");

			// (4) Update flags
			connected = true;
			connectReader1 = true;

			// (5) Read reader details
			ReaderCapabilities rc = reader.ReaderCapabilities;
			String modelName = rc.getModelName();

			readerStatusMessage = String.format("IP: %s || Model: %s", readerIp, modelName);

			// (6) Success message
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Connected", "RFID Reader Connected"));

			System.out.println("RFID Reader connectReader1 = true : " + connectReader1);
			System.out.println("connectReader end : " + connectReader1);

		} catch (Exception e) {
			System.out.println("RFID ERROR: " + e.getMessage());
			e.printStackTrace();
			connected = false;
			startReadingdisable = false;

			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Connection Failed", "Could not connect to RFID Reader"));

			e.printStackTrace();
		}
	}

	public void disconnectReader() {
		System.out.println("disconnected");
		startReadingdisable = false;
		readerStatusMessage = null;
		try {

			connectReader1 = false;
			if (reader != null && reader.isConnected()) {
				reader.disconnect();
				connected = false;
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Disconnected", "RFID Reader Disconnected"));

				System.out.println("RFID Reader disconnected");
				connectReader1 = false;
			} else {
				connected = false;
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_WARN, "Not Connected", "Reader is not connected"));
			}
		} catch (Exception e) {
			connected = false;
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Could not disconnect reader"));
			e.printStackTrace();
		}
	}

	public void connectReaderSimple() {

		String ip = readerIp;
		int port = 5084;

		try {
			reader = new RFIDReader(ip, port, 0);
			System.out.println("reader  conneccted");
			reader.connect();
			System.out.println("reader  after  conneccted");

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Connected", "RFID Reader Connected Successfully"));

			System.out.println("RFID Reader Connected (Simple Method)");

		} catch (Exception e) {

			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Connection Failed", "Could not connect to RFID Reader"));

			System.out.println("RFID Reader Not Connected (Simple Method)");
			e.printStackTrace();
		}
	}

	public static boolean runTest() {
		// reader.Actions.TagAccess.vo
		// rm.

		System.out.println("Testing RFID reader...");
		reader = new RFIDReader("192.168.1.10", 5084, 0);
		// ReaderManagement rm = new ReaderManagement();
		TagStorageSettings s = new TagStorageSettings();
		// s.

		LedInfo ledInfo = new LedInfo(LED_COLOR.LED_YELLOW, 1, false);
		try {
			// reader.setLogin(new LoginInfo("admin", "change"));
			reader.connect();
			System.out.println("Connected? " + reader.isConnected());
			if (!reader.isConnected()) {
				System.out.println("reader is not connected" + reader);
			}

			if (!reader.isConnected())
				return true;
			testAntennaHealth(reader);

			int gpoPorts = reader.ReaderCapabilities.getNumGPIPorts();
			System.out.println("GPO Ports Available: " + gpoPorts);

			int portNumber = 1;

			if (portNumber > gpoPorts) {
				System.out.println("Invalid GPO port!");
			} else {
				System.out.println("Turning ON GPO port " + portNumber);

				reader.Config.GPO.setPortState(portNumber, GPO_PORT_STATE.TRUE);

				Thread.sleep(2000);

				System.out.println("GPO " + portNumber + " is now ON.");
				reader.Config.GPO.setPortState(portNumber, GPO_PORT_STATE.FALSE);

				reader.Config.GPO.setPortState(2, GPO_PORT_STATE.TRUE);
				Thread.sleep(2000);
				reader.Config.GPO.setPortState(2, GPO_PORT_STATE.FALSE);
			}

		} catch (Exception e) {
			System.out.println("Reader Error: " + e.getMessage());

		} finally {
			try {
				if (reader.isConnected()) {
					getString();
					reader.disconnect();
					System.out.println("Disconnected.");
				}
			} catch (Exception ignored) {
			}
		}
		return false;
	}

	public static void testAntennaHealth(RFIDReader reader) {
		AntennaInfo info;
		try {
			Antennas.AntennaRfConfig antennaRfConfig = reader.Config.Antennas.getAntennaRfConfig(1);
			int transmitPowerIndex = antennaRfConfig.getTransmitPowerIndex();
			System.out.println("transmitPowerIndex" + transmitPowerIndex);
			TriggerInfo triggerInfo = new TriggerInfo();

			int antennaCount = reader.ReaderCapabilities.getNumAntennaSupported();
			short[] availableAntennas = reader.Config.Antennas.getAvailableAntennas();
			System.out.println("availableAntennas" + availableAntennas);
			System.out.println("Total Antennas: " + antennaCount);

			for (int ant = 1; ant <= antennaCount; ant++) {

				System.out.println("Testing Antenna " + ant + "...");

				short[] antList = { (short) ant };
				AntennaInfo antennaInfo = new AntennaInfo(antList);
				short[] antennaID = antennaInfo.getAntennaID();

				reader.Actions.Inventory.perform();

				Thread.sleep(2000);

				TagData[] tags = reader.Actions.getReadTags(100);

				reader.Actions.Inventory.stop();

				if (tags == null || tags.length == 0) {
					System.out.println("Antenna " + ant + ": 🔴 NOT CONNECTED or FAULTY");
				} else {
					System.out.println("Antenna " + ant + ": 🟢 OK (" + tags.length + " tags seen)");
				}
			}

		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	public static void getString() {
		System.out.println("connetion Reader MANAGER");

		try {
			ReaderManagement rm = new ReaderManagement();

			LoginInfo loginfo = new LoginInfo("192.168.1.10", "admin", "change", SECURE_MODE.HTTP, true);
			String firwareVersion = reader.ReaderCapabilities.getFirwareVersion();
			System.out.println("firwareVersion" + firwareVersion);
			SystemInfo systemInfo = rm.getSystemInfo();

			System.out.println("getReaderName" + systemInfo.getReaderName());
			System.out.println("getRadioFirmwareVersion" + systemInfo.getRadioFirmwareVersion());
			System.out.println("getCPUUsageForSystemProcesses" + systemInfo.getCPUUsageForSystemProcesses());
			System.out.println("getReaderLocation" + systemInfo.getReaderLocation());

		}

		catch (OperationFailureException exception) {
			System.out.println("Error: " + exception.getMessage());
		} catch (InvalidUsageException e) {
			e.printStackTrace();
		}
		{

		}

	}

	public static void main(String[] args) {
		runTest();

	}

	@Override
	public void eventStatusNotify(RfidStatusEvents arg0) {
		// TODO Auto-generated method stub

	}

	public boolean isConnected() {
		return connected;
	}

	public List<PathInfoModel> getAllPathInfo() {
		return allPathInfo;
	}

	public void setAllPathInfo(List<PathInfoModel> allPathInfo) {
		this.allPathInfo = allPathInfo;
	}

	public void setConnected(boolean connected) {
		this.connected = connected;
	}

	public String getReaderStatusMessage() {
		return readerStatusMessage;
	}

	public void setReaderStatusMessage(String readerStatusMessage) {
		this.readerStatusMessage = readerStatusMessage;
	}

	/*
	 * public void startReading() {
	 * 
	 * System.out.println("Start Reading clicked");
	 * 
	 * if (readerManager == null) { System.out.println("ReaderManager is null");
	 * return; }
	 * 
	 * // start reader inventory readerManager.startReading();
	 * 
	 * startReadingdisable = true;
	 * 
	 * // get current scanned tag String rfidTag = readerManager.getLastTag();
	 * 
	 * if (rfidTag != null && !rfidTag.isEmpty()) { cardNumber = rfidTag;
	 * System.out.println("RFID TAG = " + cardNumber); } else {
	 * System.out.println("Waiting for tag..."); } }
	 */

	public void stopReading() {

	}

	public boolean isStartReadingdisable() {

		return startReadingdisable;
	}

	public void setStartReadingdisable(boolean startReadingdisable) {
		this.startReadingdisable = startReadingdisable;
	}

	public void disconnectReadertest() {
		if (reader != null && reader.isConnected()) {
			try {
				// reader.disconnect();
				readerManager.disconnectReader();
				connected = false;
				reader = null; // Reset the reader instance
				System.out.println("RFIDReader disconnected successfully.");
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void connectReadertest() {
		getReaderInstance(readerIp, port); // Get or create the singleton instance
		if (connected) {
			System.out.println("Reader connected successfully.");
		} else {
			System.out.println("Failed to connect to the reader.");
		}
	}

	public static RFIDReader getReaderInstance(String readerIp, int port) {
		if (reader == null) {
			synchronized (ZebraRFIDConnection.class) {
				if (reader == null) { // Double-checked locking
					try {
						System.out.println("Creating new RFIDReader instance...");
						reader = new RFIDReader(readerIp, port, 0);
						FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
								"Connected", " " + readerIp + "Reader Connected"));
						reader.connect();
						/*
						 * ; connectReader1 = true;
						 */
						connected = true;

					} catch (Exception e) {
						connected = false;
						e.printStackTrace();
					}
				}
			}
		}
		return reader; // Return the singleton instance
	}

	public String deallocationAPICredentials() {
		// sapUserId sapUserPass

		String userCredential = sapUserId + ":" + sapUserPass;
		plantList = cardService.getAllPlantCode();

		System.out.println("cardService.getAllPlantCode();" + plantList);
		return userCredential;
		// userCredential = userName+":"+pwd;
	}

	private GateApiModel fetchAllocationApi(String gateSlipNo, String vehicletype, String plantcode) {
		System.out.println("Calling API");

		String plantNo = plantcode;
		System.out.println("Plant code: " + plantcode);
		String apiParam = "sap-client=" + sapClientNo + "&gateslip=" + gateSlipNo + "&plant=" + plantNo + "&vehtype="
				+ vehicletype;
		String apiOrg = sapApiEntry + apiParam;
		String api = apiOrg; // change to api = apiOrg for production environment
		System.out.println("Fetch API: " + apiOrg);

		GateApiModel apiResponse = new GateApiModel();
		HttpURLConnection hr = null;

		try {
			URL url = new URL(api);
			String userCredentials = deallocationAPICredentials();
			byte[] encodedAuth = Base64.getEncoder().encode(userCredentials.getBytes());
			String basicAuth = "Basic " + new String(encodedAuth);

			hr = (HttpURLConnection) url.openConnection();
			hr.setRequestMethod("GET");
			hr.setRequestProperty("Authorization", basicAuth);

			// Setting timeouts for the connection and reading data
			hr.setConnectTimeout(5000); // 5 seconds to connect
			hr.setReadTimeout(5000); // 5 seconds to read the response

			// Check for HTTP response code
			int responseCode = hr.getResponseCode();
			if (responseCode == HttpURLConnection.HTTP_OK) { // 200 OK
				StringBuffer sb = new StringBuffer();
				try (BufferedReader br = new BufferedReader(new InputStreamReader(hr.getInputStream()))) {
					String line;
					while ((line = br.readLine()) != null) {
						sb.append(line);
					}
				}

				System.out.println("RAW JSON Response: " + sb.toString());

				// Parse the response to GateApiModel
				Gson gson = new GsonBuilder().create();
				apiResponse = gson.fromJson(sb.toString(), GateApiModel.class);
				System.out.println("API Call Successful" + apiResponse.getTJ_DELIVERY());
				this.vehicleData.setVehicleNo(apiResponse.getVEHICLE());
				// vehicleData.set

			} else {
				// Handle non-200 HTTP responses
				String errorMsg = "API call failed with HTTP response code: " + responseCode + " - "
						+ hr.getResponseMessage();
				System.err.println(errorMsg);
				throw new RuntimeException(errorMsg);
			}
		} catch (MalformedURLException e) {
			System.err.println("Invalid URL: " + e.getMessage());
			e.printStackTrace();
			throw new RuntimeException("Invalid URL provided", e);
		} catch (IOException e) {
			System.err.println("I/O error during API request: " + e.getMessage());
			e.printStackTrace();
			throw new RuntimeException("Network or I/O error during API request", e);
		} catch (Exception e) {
			// General error handling
			System.err.println("Error occurred during API call: " + e.getMessage());
			e.printStackTrace();
			throw new RuntimeException("Error occurred during API call", e);
		} finally {
			if (hr != null) {
				hr.disconnect(); // Close the connection
			}
		}

		return apiResponse;
	}

	public void eventChange() {
		System.out.println("plantChange Details...");
		System.out.println("Gate Slip No: " + vehicleData.getGateSlipNo());
		System.out.println("Vehicle Type: " + vehicleData.getVehicleType());
		System.out.println("Plant Code: " + vehicleData.getPlantCode());
	}

	public void fetchDetailss() {
		System.out.println("getPathDatagetPathDatagetPathData" + selectedPath);
		System.out.println("Fetching Details...");
		String lastTag = readerManager.getLastTag();
		System.out.println("lastTag" + lastTag);
		tag = "E280689400005014C8B3486A";
		cardStatusList = cardService.getCardStatus(lastTag);
		String gateSlipNo = vehicleData.getGateSlipNo(); // Gate Slip No
		String vehicleType = vehicleData.getVehicleType(); // Vehicle Type (LOADING/UNLOADING/TRANSFER)
		String plantCode = vehicleData.getPlantCode(); // Plant Code
		vehicleData.getGetPlantCode();

		if (gateSlipNo == null || gateSlipNo.isEmpty() || vehicleType == null || vehicleType.isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "All fields must be filled"));
			System.out.println();
			return;
		}

		// Call the API to fetch the details
		System.out.println("response----- call the API to fetch the details");
		apiResponse = fetchAllocationApi(gateSlipNo, vehicleType, plantCode);
		System.out.println("response-----");
		List<MultiMaterialDetail> tj_DELIVERY = apiResponse.getTJ_DELIVERY();

		// System.out.println("-------------------------" + tj_DELIVERY.toString());
		apiResponseFetched = true;
		enableDriverInput = false;
		// Check if the response is valid, and then store it in the model object
		if (apiResponse.getDRIVERNAME() == null || apiResponse.getDRIVERNAME().trim().isEmpty()) {
			enableDriverInput = true;
		}
		if (apiResponse != null) {
			// vehicleData.setApiResponse(response); // Store the response in the
			// vehicleData object

		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No data found for the given details"));
		}
	}

	public void restartReader() {

		ReaderManagement readerManagement = new ReaderManagement();
		// Replace "hostName" with your FX7500 reader's IP address or hostname
		String hostName = readerIp;
		/// readerIp
		// Replace "userName" and "password" with your reader's credentials
		LoginInfo loginInfo = new LoginInfo(readerIp, "admin", "change", SECURE_MODE.HTTP, false);

		try {
			// Login to the reader for management operations
			readerManagement.login(loginInfo, READER_TYPE.FX);

			System.out.println("Logging in and attempting to restart the reader...");

			// Perform the restart operation
			readerManagement.restart();
			ReaderInfo readerInfo = readerManagement.getReaderInfo();

			System.out.println("readerInforeaderInfo" + readerInfo.toString());

			System.out.println("Reader restart command issued successfully.");
			// Note: The connection will be lost after the restart command is sent.
			// You will need to re-establish connection after the reader finishes rebooting
			// (approx. 30 seconds).

		} catch (InvalidUsageException e) {
			System.err.println("Invalid usage: " + e.getMessage());
			e.printStackTrace();
		} catch (OperationFailureException e) {
			System.err.println("Operation failed: " + e.getMessage());
			e.printStackTrace();
		} finally {
			// It's good practice to log out if the restart failed for some reason
			try {
				readerManagement.logout();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	public void getRfIdTag() {

	}

	/*
	 * public void onPathSelect() { // Log the selected path code
	 * System.out.println("Selected Path Code: " + selectPath); PathInfoModel path2
	 * = new PathInfoModel(); // Fetch full details of the selected path based on
	 * pathCode for (PathInfoModel path : allPathInfo) { if
	 * (path.getPathCode().equals(selectPath)) { path2 = path; break; } }
	 * 
	 * // Log the full details of the selected path
	 * System.out.println("Selected Path Info: " + path2.getPathName()); }
	 */

	/*
	 * public static void testAntennaHealth(RFIDReader reader) { try { int
	 * antennaCount = reader.ReaderCapabilities.getNumAntennaSupported();
	 * System.out.println("Total Antennas Supported: " + antennaCount);
	 * System.out.println("===================================="); RfidStatusEvents
	 * sa= new RfidStatusEvents(sa); for (int ant = 1; ant <= antennaCount; ant++) {
	 * 
	 * System.out.println("Checking Antenna " + ant + "...");
	 * 
	 * try { Antennas.AntennaRfConfig rfConfig =
	 * reader.Config.Antennas.getAntennaRfConfig(ant);
	 * System.out.println("get antenna Confuguration"+rfConfig);
	 * reader.Config.Antennas.setAntennaRfConfig(ant, rfConfig);
	 * 
	 * System.out.println("Antenna " + ant + ": GOOD Hardware OK)");
	 * 
	 * } catch (Exception e) {
	 * 
	 * System.out.println("Antenna " + ant + ":  NOT CONNECTED or FAULTY");
	 * System.out.println("Reason: " + e.getMessage()); }
	 * 
	 * System.out.println("------------------------------------"); }
	 * 
	 * } catch (Exception e) { System.out.println("Error checking antennas: " +
	 * e.getMessage()); } }
	 */

	@Override
	public void eventReadNotify(RfidReadEvents events) {

		TagData[] tags = reader.Actions.getReadTags(100);

		if (tags != null) {

			for (TagData tag : tags) {

				cardNumber = tag.getTagID();

				try {
					reader.Actions.Inventory.stop();
					System.out.println("Inventory Stoped");

				} catch (InvalidUsageException | OperationFailureException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				// startReadingdisable = true;

				System.out.println("TAG DETECTED : " + cardNumber);

				break; // take first tag
			}
		}
	}

	public DeallocationApiModel callDeallocationAPI(String gateSlip, String vehicleType, String plant) {

		DeallocationApiModel response = null;

		try {

			String apiParam = "sap-client=" + sapClientNo + "&gateslip=" + gateSlip + "&plant=" + plant + "&vehtype="
					+ vehicleType;

			String apiUrl = sapApiEntryExist + apiParam;

			URL url = new URL(apiUrl);

			String userCredentials = sapUserId + ":" + sapUserPass;
			String basicAuth = "Basic " + Base64.getEncoder().encodeToString(userCredentials.getBytes());

			HttpURLConnection conn = (HttpURLConnection) url.openConnection();

			conn.setRequestMethod("GET");
			conn.setRequestProperty("Authorization", basicAuth);
			conn.setConnectTimeout(5000);
			conn.setReadTimeout(5000);

			if (conn.getResponseCode() == 200) {

				BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));

				StringBuilder json = new StringBuilder();
				String line;

				while ((line = br.readLine()) != null) {
					json.append(line);
				}

				br.close();

				Gson gson = new Gson();

				// 🔥 IMPORTANT (your API returns ARRAY)
				DeallocationApiModel[] arr = gson.fromJson(json.toString(), DeallocationApiModel[].class);

				if (arr != null && arr.length > 0) {
					response = arr[0]; // take first
				}
			}

			conn.disconnect();

		} catch (Exception e) {
			e.printStackTrace();
		}

		return response;
	}

	/*
	 * public void deallocateCard() { System.out.println("Gate Slip No: " +
	 * vehicleData.getGateSlipNo()); System.out.println("Vehicle Type: " +
	 * vehicleData.getVehicleType()); System.out.println("Plant Code: " +
	 * vehicleData.getPlantCode()); String gateSlipNo = vehicleData.getGateSlipNo();
	 * String vehicleType = vehicleData.getVehicleType(); String plantCode =
	 * vehicleData.getPlantCode(); DeallocationApiModel callDeallocationAPI =
	 * callDeallocationAPI(gateSlipNo, vehicleType, plantCode);
	 * System.out.println("callDeallocationAPI" + callDeallocationAPI); String
	 * etweight = callDeallocationAPI.getETWEIGHT(); String ltweight =
	 * callDeallocationAPI.getLTWEIGHT(); String unit1 =
	 * callDeallocationAPI.getUNIT1();
	 * 
	 * 
	 * String tag = readerManager.getLastTag(); String user = (String)
	 * FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
	 * .get("LOGGED_USER"); boolean activeTrip = cardService.isCardActive(tag);
	 * 
	 * if (!activeTrip) {
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_WARN, "No Active Trip",
	 * "Card is not allocated. Please allocate first."));
	 * 
	 * return; }
	 * 
	 * boolean success = cardService.deallocateCard(gateSlipNo, vehicleType,
	 * etweight, ltweight, unit1);
	 * 
	 * if (success) {
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
	 * "Card Deallocated Successfully"));
	 * 
	 * } else {
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_WARN, "Path Incomplete",
	 * "Vehicle has not reached exit gate")); } }
	 */
	
	public void deallocateCard() {

	    String tag = readerManager.getLastTag();
	    String user = (String) FacesContext.getCurrentInstance()
	            .getExternalContext().getSessionMap().get("LOGGED_USER");

	    boolean activeTrip = cardService.isCardActive(tag);

	    if (!activeTrip) {
	        FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_WARN,
	                "No Active Trip", "Card is not allocated"));
	        return;
	    }

	    // 🔥 CALL API
	    DeallocationApiModel api = callDeallocationAPI(
	            vehicleData.getGateSlipNo(),
	            vehicleData.getVehicleType(),
	            vehicleData.getPlantCode()
	    );

	    String inWeight = "0";
	    String outWeight = "0";
	    String unit = "";

	    if (api != null) {
	        inWeight = api.getETWEIGHT();
	        outWeight = api.getLTWEIGHT();
	        unit = api.getUNIT1();
	    }

	    // ✅ SINGLE CALL ONLY
	    boolean success = cardService.deallocateCard(
	            tag, user, inWeight, outWeight, unit
	    );

	    if (success) {
	        FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_INFO,
	                "Success", "Card Deallocated Successfully"));
	        // 🔥 RESET ALL DATA (IMPORTANT)
	        vehicleData = new VehicleDataModel();   // clear form
	        selectedPath = null;
	        apiResponse = null;
	        apiResponseFetched = false;
	        enableDriverInput = false;
	        cardStatusList = null;
	        tag = null;

	        // 🔥 CLEAR RFID LAST TAG (IMPORTANT)
	        readerManager.setLastTag(null);
	    } else {
	        FacesContext.getCurrentInstance().addMessage(null,
	                new FacesMessage(FacesMessage.SEVERITY_WARN,
	                "Path Incomplete", "Vehicle has not reached exit"));
	    }
	}
	
	
	public void checkBeforeDeallocate() {

		String tag = readerManager.getLastTag();

		System.out.println("TAG = " + tag);

		cardStatusList = cardService.getCardStatus(tag);

		System.out.println("Status Size = " + cardStatusList.size());
	}

	/* Confirm deallocation */

	public void confirmDeallocate() {
		String gateSlipNo = vehicleData.getGateSlipNo();
		String vehicleType = vehicleData.getVehicleType();
		String plantCode = vehicleData.getPlantCode();
		DeallocationApiModel callDeallocationAPI = callDeallocationAPI(gateSlipNo, vehicleType, plantCode);
		System.out.println("callDeallocationAPI" + callDeallocationAPI);
		String etweight = callDeallocationAPI.getETWEIGHT();
		String ltweight = callDeallocationAPI.getLTWEIGHT();
		String unit1 = callDeallocationAPI.getUNIT1();
		
		boolean allDone = true;
		String user = (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
				.get("LOGGED_USER");

		for (CardStatusModel s : cardStatusList) {

			if ("PENDING".equals(s.getStatus())) {
				allDone = false;
				break;
			}
		}

		if (!allDone) {

			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
					"Path Incomplete", "Vehicle has not completed all locations"));

			return;
		}

		boolean result = cardService.deallocateCard(gateSlipNo, vehicleType, etweight, ltweight, unit1);
		if (result) {

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Card Deallocated Successfully"));

		}

	}

}
