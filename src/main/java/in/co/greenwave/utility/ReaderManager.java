package in.co.greenwave.utility;

import javax.annotation.PreDestroy;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ApplicationScoped;
import javax.faces.bean.ManagedBean;
import javax.faces.context.FacesContext;

/*import java.util.logging.Level;
import java.util.logging.Logger;*/

import com.mot.rfid.api3.Events.ReadEventData;
import com.mot.rfid.api3.OperationFailureException;
import com.mot.rfid.api3.RFIDReader;
import com.mot.rfid.api3.RfidEventsListener;
import com.mot.rfid.api3.RfidReadEvents;
import com.mot.rfid.api3.RfidStatusEvents;

import in.co.greenwave.service.TagRegisterService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@ManagedBean(name = "readerManager")
@ApplicationScoped
public class ReaderManager implements RfidEventsListener {

	//private static final Logger LOG = Logger.getLogger(ReaderManager.class.getName());
	private static final Logger LOG = LoggerFactory.getLogger(ReaderManager.class);
	private RFIDReader reader;
	private boolean connected = false;

	private int readCount = 0;

	private volatile boolean tagCaptured = false;
	private String lastTag;
	private int touchCount = 0;
	private boolean reading = false;
	private String readerStatusMessage;
	private String cardNumber;

	private static final String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

	private static boolean connectReader1;
	private boolean startReadingdisable;

	private long lastReadTime = 0;
	private static final long TOUCH_GAP_MS = 1500; // 1.5 seconds

	private final String readerIp = PropertyLoader.get("rfid.reader.ip");
	private final int readerPort = Integer.parseInt(PropertyLoader.get("rfid.reader.port"));

	private TagRegisterService tagservice=new TagRegisterService();
	
	/* ================= CONNECT ================= */
	private volatile boolean cardNotRegistered = false;
	public void resetCardMessage() {
	    cardNotRegistered = false;
	    tagDetected = false;
	}
	public boolean isCardNotRegistered() {
	    return cardNotRegistered;
	}

	public void setCardNotRegistered(boolean cardNotRegistered) {
	    this.cardNotRegistered = cardNotRegistered;
	}
	public synchronized void connect1() {
		try {
			if (reader == null || !connected) {
				reader = new RFIDReader(readerIp, readerPort, 0);
				reader.connect();

				reader.Events.addEventsListener(this);
				reader.Events.setTagReadEvent(true);

				connected = true;
				reading = false;
			//	LOG.info("RFID Reader connected");
			}
		} catch (Exception e) {
			connected = false;
			//LOG.log(Level.SEVERE, "Reader connection failed", e);
		}
	}

	public synchronized void connectReaderMamnager() {
		FacesContext facesContext = FacesContext.getCurrentInstance();

		try {
			// reader.disconnect();
			// System.out.println("reader.disconnect();" +reader.disconnect());
			// 🔴 Already connected
			if (reader != null && reader.isConnected()) {

			//	LOG.warning("Reader already connected, skipping connect()");
				System.out.println("Reader already connected, skipping connect()");

				facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Already Connected",
						"RFID Reader is already connected"));
				return;
			}

			// 🟢 Connect reader
			reader = new RFIDReader(readerIp, readerPort, 0);
			reader.connect();

			reader.Events.addEventsListener(this);
			reader.Events.setTagReadEvent(true);
			connected = true;
			reading = false;
			String readerModel = reader.ReaderCapabilities.getModelName();
			readerStatusMessage = String.format("IP: %s || Model: %s", readerIp, readerModel);
			facesContext.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Connected", "RFID Reader connected successfully"));

			//LOG.info("RFID Reader connected successfully");
			LOG.info("RFID Reader connected successfully");
		} catch (OperationFailureException e) {
			connected = false;
			// disconnectReader();
			//LOG.severe("Reader rejected connection (busy / session exists)");
			e.printStackTrace();

			facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Connection Failed",
					"Reader is busy or already in use. Try disconnecting first."));

		} catch (Exception e) {
			connected = false;
			 LOG.error("Reader connection failed", e);
			// disconnectReader();
	//		LOG.severe("Unexpected reader connection error");
			e.printStackTrace();

			facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Connection Error",
					"Unable to connect to RFID Reader"));
		}
	}

	/* ================= DISCONNECT ================= */

	/*
	 * public synchronized void disconnectReader() {
	 * System.out.println("Disconnect clicked");
	 * 
	 * try { if (reader == null) { System.out.println("Reader object is NULL"); }
	 * else if (!reader.isConnected()) {
	 * System.out.println("Reader object exists but already disconnected"); } else {
	 * reader.disconnect();
	 * System.out.println("RFID Reader disconnected successfully"); }
	 * 
	 * // ALWAYS reset state connected = false; startReadingdisable = false;
	 * readerStatusMessage = null; connectReader1 = false;
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_INFO, "Disconnected",
	 * "RFID Reader Disconnected"));
	 * 
	 * } catch (Exception e) { connected = false;
	 * 
	 * FacesContext.getCurrentInstance().addMessage(null, new
	 * FacesMessage(FacesMessage.SEVERITY_ERROR, "Error",
	 * "Error while disconnecting RFID Reader"));
	 * 
	 * e.printStackTrace(); } }
	 */

	public synchronized void disconnectReader() {

		System.out.println("Disconnect clicked");

		try {

			if (reader != null) {

				if (reader.isConnected()) {

					// Stop inventory if running
					reader.Actions.Inventory.stop();

					// Remove listener
					reader.Events.removeEventsListener(this);

					// Disconnect
					LOG.info("Disconnect requested");

					reader.disconnect();

					LOG.info("RFID Reader disconnected successfully");

					System.out.println("RFID Reader disconnected successfully");
				}

				// 🔴 IMPORTANT
				reader = null; // reset reader object
			}

			// Reset flags
			connected = false;
			startReadingdisable = false;
			readerStatusMessage = "Reader Disconnected";
			connectReader1 = false;

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Disconnected", "RFID Reader Disconnected"));

		} catch (Exception e) {

			connected = false;
			connectReader1 = false;

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error while disconnecting RFID Reader"));

			e.printStackTrace();
		}
	}

	/* ================= START READING ================= */

	public synchronized void startReading() {
		if (!connected)
			return;

		lastTag = null;
		readCount = 0;
		lastReadTime = 0;
		tagDetected = false;
		try {
			LOG.info("Starting inventory...");
			reader.Actions.Inventory.perform();
			System.out.println("📡 Inventory started");
			reading = true;
			startReadingdisable = true;
			
			LOG.info("📡 Inventory started");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/* ================= STOP READING ================= */

	public synchronized void stopReading() {
		try {
			if (reader != null && reader.isConnected()) {
				LOG.info("Stopping inventory...");

				reader.Actions.Inventory.stop();

				LOG.info("🛑 Inventory stopped");
				resetTagData();
				reading = false;
				startReadingdisable = false;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/* ================= RFID EVENT ================= */
	public boolean isTagDetected() {
	    return tagDetected;
	}
	private boolean tagDetected = false;
	@Override
	public synchronized void eventReadNotify(RfidReadEvents events) {

	    ReadEventData red = events.getReadEventData();
	    if (red == null || red.tagData == null)
	        return;

	    //String epc = red.tagData.getTagID();
	    String epc = red.tagData.getTagID().trim().toUpperCase();
	    System.out.println("epc"+epc);
	    long now = System.currentTimeMillis();

	    // FIRST TAG
	    if (lastTag == null) {

	        lastTag = epc;
	        touchCount = 1;
	        lastReadTime = now;

	        startReadingdisable = true;
	        tagDetected = true;

	        // 🔴 STOP READING AFTER FIRST TAG
	        try {
	            reader.Actions.Inventory.stop();
	            System.out.println("🛑 Inventory stopped after first tag");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        boolean registered = tagservice.isTagRegistered(epc);

	        if (!registered) {
	            cardNotRegistered = true;
	            System.out.println("🚨 CARD NOT REGISTERED → " + epc);
	        } else {
	            cardNotRegistered = false;
	            System.out.println("✅ REGISTERED → " + epc);
	        }

	        System.out.println("🟢 FIRST TOUCH → " + epc);

	        return;
	    }

	    // NEW TAG DETECTED
	    if (!epc.equals(lastTag)) {

	        lastTag = epc;
	        tagDetected = true; 
	        boolean registered = tagservice.isTagRegistered(epc);

	        if (!registered) {
	            cardNotRegistered = true;
	        } else {
	            cardNotRegistered = false;
	        }

	        touchCount = 1;
	        lastReadTime = now;

	        System.out.println("🔵 NEW TAG → " + epc + " Registered = " + registered);

	        return;
	    }

	    // SAME TAG debounce
	    if ((now - lastReadTime) < TOUCH_GAP_MS) {
	        return;
	    }

	    touchCount++;
	    lastReadTime = now;

	    System.out.println("🖐️ TOUCH COUNT → " + touchCount);
	}

	@Override
	public void eventStatusNotify(RfidStatusEvents events) {
	}

	@PreDestroy
	public void shutdown() {
		System.out.println("pre destroyer of ReaDER MANAGMENRT");
		try {
			disconnectReader();
			reader = null;
			System.out.println("reader" + reader.isConnected());
		} catch (Exception ignored) {
		}
	}

	private synchronized void resetTagData() {
		lastTag = null;
		touchCount = 0;
		lastReadTime = 0;
	}
	/* ================= GETTERS ================= */

	public String randomAlphaNumeric(int count) {
		StringBuilder builder = new StringBuilder();
		while (count-- != 0) {
			int character = (int) (Math.random() * ALPHA_NUMERIC_STRING.length());
			builder.append(ALPHA_NUMERIC_STRING.charAt(character));
		}
		return builder.toString();
	}

	public String getLastTag() {
		return lastTag;
	}

	public boolean isConnected() {
		return connected;
	}

	public int getReadCount() {
		return readCount;
	}

	public int getTouchCount() {
		return touchCount;
	}

	public void setTouchCount(int touchCount) {
		this.touchCount = touchCount;
	}

	public boolean isConnectEnabled() {
		return !connected;
	}

	public boolean isDisconnectEnabled() {
		return connected && !reading;
	}

	public boolean isStartEnabled() {
		return connected && !reading;
	}

	public boolean isStopEnabled() {
		return connected && reading;
	}

	public String getReaderStatusMessage() {
		return readerStatusMessage;
	}

	public void setReaderStatusMessage(String readerStatusMessage) {
		this.readerStatusMessage = readerStatusMessage;
	}

	public static boolean isConnectReader1() {
		return connectReader1;
	}

	public static void setConnectReader1(boolean connectReader1) {
		ReaderManager.connectReader1 = connectReader1;
	}

	public boolean isStartReadingdisable() {
		return startReadingdisable;
	}

	public void setStartReadingdisable(boolean startReadingdisable) {
		this.startReadingdisable = startReadingdisable;
	}
	public void setLastTag(String lastTag) {
		this.lastTag = lastTag;
	}

}
