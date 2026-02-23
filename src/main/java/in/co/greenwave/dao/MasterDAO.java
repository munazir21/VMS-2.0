package in.co.greenwave.dao;

import java.util.List;

public interface MasterDAO<T> {

	/**
	 * Will return all the data for that class
	 * @Param: none   
	 * @return returns List<T> containing all the information of the table
	 **/
	public List<T> getAll();
	
	/**
	 * Insert the data in the DB of that model
	 * @Param: Object of the type of desired class   
	 * @return: true : data successfully inserted,false : failed to insert data
	 *  
	 **/
	public boolean insertData(T data);
	
	/**
	 * Update the data in the database of that model
	 * @Param: Object of the type of desired class   
	 * @return: true : data successfully updated,false : failed to update data
	 **/
	public boolean update(T data);
	
	
	/**
	 * delete the data in the database of that model
	 * @Param: Object of the type of desired class   
	 * @return: true : data successfully updated,false : failed to update data
	 **/
	public boolean delete(T data);
	
	
}
