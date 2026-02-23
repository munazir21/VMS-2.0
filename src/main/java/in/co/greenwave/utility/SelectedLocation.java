package in.co.greenwave.utility;

public class SelectedLocation {

	 private int sequence;
	    private String locationCode;
	 
	    
	    
	    public SelectedLocation() {
			super();
		}


		public SelectedLocation(int sequence, String locationCode) {
			super();
			this.sequence = sequence;
			this.locationCode = locationCode;
		}

	    
		public int getSequence() {
			return sequence;
		}
		public void setSequence(int sequence) {
			this.sequence = sequence;
		}
		public String getLocationCode() {
			return locationCode;
		}
		public void setLocationCode(String locationCode) {
			this.locationCode = locationCode;
		}


		@Override
		public String toString() {
			return "SelectedLocation [sequence=" + sequence + ", locationCode=" + locationCode + "]";
		}
		
	    // getters & setters
	    
	    
	}