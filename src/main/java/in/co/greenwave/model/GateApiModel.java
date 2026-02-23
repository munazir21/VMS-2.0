package in.co.greenwave.model;

import java.util.ArrayList;
import java.util.List;

public class GateApiModel {
	private String GATESLIP	;//String	Gate Slip Number
	private String VEHICLE	;//String	Vehicle Number
	private String MATERIAL	;//String	Material Description
	private String DRIVERNAME;//	String	Driver Name
	private String ENTRYDATE;//	String	Entry Date (Gate in Date)
	private String ENTRYTIME;//	String	Entry Time (Gate in Time)
	private String PLANT;//	String	Plant
	private String VEHTYPE;//	String	Vehicle Type (LOADING, UNLOADING)
	private String MATTYPE;//	String	Material Type
	private String MATCODE;//	String	Material Code
	private List<MultiMaterialDetail> TJ_DELIVERY;//	JSON Array	Array/List of Objects (Delivery Detail)
	
	public String getGATESLIP() {
		return GATESLIP;
	}
	public void setGATESLIP(String gATESLIP) {
		GATESLIP = gATESLIP;
	}
	public String getVEHICLE() {
		return VEHICLE;
	}
	public void setVEHICLE(String vEHICLE) {
		VEHICLE = vEHICLE;
	}
	public String getMATERIAL() {
		return MATERIAL;
	}
	public void setMATERIAL(String mATERIAL) {
		MATERIAL = mATERIAL;
	}
	public String getDRIVERNAME() {
		return DRIVERNAME;
	}
	public void setDRIVERNAME(String dRIVERNAME) {
		DRIVERNAME = dRIVERNAME;
	}
	public String getENTRYDATE() {
		return ENTRYDATE;
	}
	public void setENTRYDATE(String eNTRYDATE) {
		ENTRYDATE = eNTRYDATE;
	}
	public String getENTRYTIME() {
		return ENTRYTIME;
	}
	public void setENTRYTIME(String eNTRYTIME) {
		ENTRYTIME = eNTRYTIME;
	}
	public String getPLANT() {
		return PLANT;
	}
	public void setPLANT(String pLANT) {
		PLANT = pLANT;
	}
	public String getVEHTYPE() {
		return VEHTYPE;
	}
	public void setVEHTYPE(String vEHTYPE) {
		VEHTYPE = vEHTYPE;
	}
	public String getMATTYPE() {
		return MATTYPE;
	}
	public void setMATTYPE(String mATTYPE) {
		MATTYPE = mATTYPE;
	}
	public String getMATCODE() {
		return MATCODE;
	}
	public void setMATCODE(String mATCODE) {
		MATCODE = mATCODE;
	}
	public List<MultiMaterialDetail> getTJ_DELIVERY() {
		return TJ_DELIVERY;
	}
	public void setTJ_DELIVERY(List<MultiMaterialDetail> tJ_DELIVERY) {
		TJ_DELIVERY = tJ_DELIVERY;
	}
	
	
	public GateApiModel() {
		super();
	}


	public class MultiMaterialDetail {
		private String	VBELN;//String	Delivery Order Number
			private String POSNR;//	String	Delivery line Item number
			private String MATNR;//	String	Material Number
			private String MAKTX;//	String	Material Description (Short Text)
			private double LFIMG;//	String	Quantity
			private String MEINS;//	String	Base Unit of Measure
			
			@Override
			public String toString() {
				return "MultiMaterialDetail [VBELN=" + VBELN + ", POSNR=" + POSNR + ", MATNR=" + MATNR + ", MAKTX=" + MAKTX
						+ ", LFIMG=" + LFIMG + ", MEINS=" + MEINS + "]";
			}
			public String getMatCode() {
				return MATNR;
			}
			public String getMaterial() {
				return MAKTX;
			}
			public double getQuantity() {
				return LFIMG;
			}
			public String getUnit() {
				return MEINS;
			}
			
			
			public String getVBELN() {
				return VBELN;
			}
			public String getPOSNR() {
				return POSNR;
			}
			public String getMATNR() {
				return MATNR;
			}
			public String getMAKTX() {
				return MAKTX;
			}
			public double getLFIMG() {
				return LFIMG;
			}
			public String getMEINS() {
				return MEINS;
			}
			public void setVBELN(String vBELN) {
				VBELN = vBELN;
			}
			public void setPOSNR(String pOSNR) {
				POSNR = pOSNR;
			}
			public void setMATNR(String mATNR) {
				MATNR = mATNR;
			}
			public void setMAKTX(String mAKTX) {
				MAKTX = mAKTX;
			}
			public void setLFIMG(double lFIMG) {
				LFIMG = lFIMG;
			}
			public void setMEINS(String mEINS) {
				MEINS = mEINS;
			}
			
			

		}


	public GateApiModel(String gATESLIP, String vEHICLE, String mATERIAL, String dRIVERNAME, String eNTRYDATE,
			String eNTRYTIME, String pLANT, String vEHTYPE, String mATTYPE, String mATCODE,
			List<MultiMaterialDetail> tJ_DELIVERY) {
		super();
		GATESLIP = gATESLIP;
		VEHICLE = vEHICLE;
		MATERIAL = mATERIAL;
		DRIVERNAME = dRIVERNAME;
		ENTRYDATE = eNTRYDATE;
		ENTRYTIME = eNTRYTIME;
		PLANT = pLANT;
		VEHTYPE = vEHTYPE;
		MATTYPE = mATTYPE;
		MATCODE = mATCODE;
		TJ_DELIVERY = tJ_DELIVERY;
	}
	@Override
	public String toString() {
		return "GateApiModel [GATESLIP=" + GATESLIP + ", VEHICLE=" + VEHICLE + ", MATERIAL=" + MATERIAL
				+ ", DRIVERNAME=" + DRIVERNAME + ", ENTRYDATE=" + ENTRYDATE + ", ENTRYTIME=" + ENTRYTIME + ", PLANT="
				+ PLANT + ", VEHTYPE=" + VEHTYPE + ", MATTYPE=" + MATTYPE + ", MATCODE=" + MATCODE + ", TJ_DELIVERY="
				+ TJ_DELIVERY + "]";
	}
	



}
