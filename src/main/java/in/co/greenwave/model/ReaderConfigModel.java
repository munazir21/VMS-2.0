package in.co.greenwave.model;

import java.util.Date;

public class ReaderConfigModel {

    private int readerID;
    private String readerName;
    private String readerModel;
    private String readerIP;
    private int readerPort;
    private String readerLocation;
    private String readerType;
    private int noOfAntennas;
    private int transmitPower;
    private String firmwareVersion;
    private String macAddress;
    private Date installationDate;
    private int status;
    private boolean running;

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public int getReaderID() {
        return readerID;
    }

    public void setReaderID(int readerID) {
        this.readerID = readerID;
    }

    public String getReaderName() {
        return readerName;
    }

    public void setReaderName(String readerName) {
        this.readerName = readerName;
    }

    public String getReaderModel() {
        return readerModel;
    }

    public void setReaderModel(String readerModel) {
        this.readerModel = readerModel;
    }

    public String getReaderIP() {
        return readerIP;
    }

    public void setReaderIP(String readerIP) {
        this.readerIP = readerIP;
    }

    public int getReaderPort() {
        return readerPort;
    }

    public void setReaderPort(int readerPort) {
        this.readerPort = readerPort;
    }

    public String getReaderLocation() {
        return readerLocation;
    }

    public void setReaderLocation(String readerLocation) {
        this.readerLocation = readerLocation;
    }

    public String getReaderType() {
        return readerType;
    }

    public void setReaderType(String readerType) {
        this.readerType = readerType;
    }

    public int getNoOfAntennas() {
        return noOfAntennas;
    }

    public void setNoOfAntennas(int noOfAntennas) {
        this.noOfAntennas = noOfAntennas;
    }

    public int getTransmitPower() {
        return transmitPower;
    }

    public void setTransmitPower(int transmitPower) {
        this.transmitPower = transmitPower;
    }

    public String getFirmwareVersion() {
        return firmwareVersion;
    }

    public void setFirmwareVersion(String firmwareVersion) {
        this.firmwareVersion = firmwareVersion;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public Date getInstallationDate() {
        return installationDate;
    }

    public void setInstallationDate(Date installationDate) {
        this.installationDate = installationDate;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

	@Override
	public String toString() {
		return "ReaderConfigModel [readerID=" + readerID + ", readerName=" + readerName + ", readerModel=" + readerModel
				+ ", readerIP=" + readerIP + ", readerPort=" + readerPort + ", readerLocation=" + readerLocation
				+ ", readerType=" + readerType + ", noOfAntennas=" + noOfAntennas + ", transmitPower=" + transmitPower
				+ ", firmwareVersion=" + firmwareVersion + ", macAddress=" + macAddress + ", installationDate="
				+ installationDate + ", status=" + status + "]";
	}
    
}