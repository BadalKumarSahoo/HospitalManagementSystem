package HospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class HospitalManagementSystem {
    private static final String url ="jdbc:mysql://127.0.0.1:3306/hospital";
    private static final String username ="root";
    private static final String password ="Badal@94";

    public static void main(String[] args) {
        try{
        Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e){
           e.printStackTrace();
        }
        Scanner scanner = new Scanner(System.in);
        try{
            Connection connection = DriverManager.getConnection(url,username,password);
            Patients patients = new Patients(connection,scanner);
            Doctor doctor = new Doctor(connection);
            System.out.println("HOSPITAL MANAGEMENT SYSTEM");
            System.out.println("1.Add Patients");
            System.out.println("2.View Patients");
            System.out.println("3.View Doctors");
            System.out.println("4.Book Appointment");
            System.out.println("5.Exit");
            System.out.println("Enter your choice :");
            int choice = scanner.nextInt();
            switch (choice){
                case 1 :
                    //Add Patients
                    patients.addPatients();
                    System.out.println();
                    break;
                case 2 :
                    //View Patients
                    patients.viewPatients();
                    System.out.println();
                    break;
                case 3 :
                    //View Doctors
                    doctor.viewDoctors();
                    System.out.println();
                    break;
                case 4 :
                    //Book Appointment
                    bookAppointment(patients,doctor,connection,scanner);
                    System.out.println();
                    break;
                case 5 :
                     return ;

                default:
                    System.out.println("Enter the valid choice !!!");
                    break;

            }
        }catch(SQLException e){
          e.printStackTrace();
        }

        }
    public static void bookAppointment(Patients patients,Doctor doctors,Connection connection,Scanner scanner){
        System.out.println("Enter Patients ID:");
        int patientID = scanner.nextInt();
        System.out.println("Enter Doctors ID:");
        int doctorsID = scanner.nextInt();
        System.out.println("Enter the Appointment Date (YYYY-MM-DD):");
        String appointmentDate = scanner.nextLine();
        if (patients.checkPatientsById(patientID) && doctors.checkDoctorsById(doctorsID)){
            if (checkDoctorAvailibility(doctorsID,appointmentDate,connection)){
                String appointmentQuery = "INSERT INTO appointments(patient_id,doctor_id,appointment_date) VALUE(?,?,?)";
                try{
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1,patientID);
                    preparedStatement.setInt(2,doctorsID);
                    preparedStatement.setString(3,appointmentDate);
                    int affectedRow = preparedStatement.executeUpdate();
                    if (affectedRow>0){
                        System.out.println("Appointment Booked");
                    }
                    else {
                        System.out.println("Failed to book appointment");
                    }
                }
                catch(SQLException e){
                    e.printStackTrace();
                }
            }
        }
        else {
            System.out.println("Either patient or doctor doesnot exist");
        }
    }
    public static boolean checkDoctorAvailibility(int id,String appointmentDate,Connection connection){
        String query = "SELECT Count(*) from appointments where doctor_id=? && appointment_date=?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1,id);
            preparedStatement.setString(2,appointmentDate);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                int count = resultSet.getInt(1);
                if (count==0){
                 return true;
                }else {
                    return false;
                }
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}
