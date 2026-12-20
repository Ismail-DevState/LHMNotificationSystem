package com.lhm.patientmanagement;

/**
* Provided interface of the PatientManagement component.
* Lets other components look up patients without knowing how they are stored.
*/
public interface IPatientData {

/**
 * @param patientId the id to look up
 * @return the patient, or null if no patient has that id
 */
Patient findPatientById(String patientId);

/**
 * @param patientId the id to look up
 * @return the patient's contact info, or null if the patient does not exist
 */
String getContactInfo(String patientId);
}