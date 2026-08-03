package cz.cuni.mff.nesporys.GUIFinanceManager;

import cz.cuni.mff.nesporys.constants.Constants;
import cz.cuni.mff.nesporys.constants.ControlMessages;
import cz.cuni.mff.nesporys.constants.ErrorMessages;
import cz.cuni.mff.nesporys.financeManager.CryptographyManager;
import cz.cuni.mff.nesporys.financeManager.DataFileController;
import cz.cuni.mff.nesporys.financeManager.FinanceManager;

import java.io.File;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Manages user login and account creation for the GUI application.
 * Handles authentication, password hashing, salt generation, and secure user data file management.
 */
public class GUILoginManager {

    private GUILoginManager() {}

    /**
     * Authenticates a user with the given username and password.
     * Verifies credentials against stored user data, hashes the password, and loads user data if successful.
     *
     * @param username the username to authenticate
     * @param password the password to authenticate
     * @param fm the FinanceManager instance to load user data into
     * @throws Exception if authentication fails or user is not found
     */
    public static void login(String username, String password, FinanceManager fm) throws Exception {
        String hashedPassword = null;
        byte[] salt = null;
        byte[] cipherKey = null;

        try (DataFileController dataFileController = new DataFileController(Constants.USERS_FILE_PATH)){
            var accounts = dataFileController.readLines(Constants.WHOLE_FILE);
            if (accounts == null) {
                throw new Exception(ErrorMessages.FILE_READ_ERROR);
            }
            boolean userExists = false;
            for (String account : accounts) {
                String[] split = account.split(Constants.SEPARATOR);
                if (split[0].equals(username)) {
                    hashedPassword = split[1];
                    salt = Base64.getDecoder().decode(split[2]);
                    userExists = true;
                    break;
                }
            }
            if (!userExists) {
                throw new Exception(ErrorMessages.USER_NOT_FOUND_ERROR);
            }
        } catch (IOException e) {
            throw new Exception(ErrorMessages.FILE_READ_ERROR);
        }

        if (password == null) {
            throw new Exception(ControlMessages.INCORRECT_PASSWORD_MESSAGE);
        }
        try{
            String hashed = CryptographyManager.hashPassword(password, salt);
            if (!hashed.equals(hashedPassword)) {
                throw new Exception(ControlMessages.INCORRECT_PASSWORD_MESSAGE);
            }
            cipherKey = CryptographyManager.generateCipherKey(password, salt);
        } catch (Exception e) {
            throw new Exception(ErrorMessages.LOGIN_USER_ERROR);
        }

        fm.loadUserData(username, cipherKey);

    }

    /**
     * Creates a new user account with the specified username and password.
     * Generates a salt and hashed password, creates user data files,
     * and writes the account information securely.
     *
     * @param username the username for the new user
     * @param password the password for the new user
     *
     * @throws Exception if the user already exists or if an error occurs
     */
    public static void createUser(String username, String password) throws Exception {
        try (DataFileController dataFileController = new DataFileController(Constants.USERS_FILE_PATH)){
            var accounts = dataFileController.readLines(Constants.WHOLE_FILE);
            if (accounts == null) {
                throw new Exception(ErrorMessages.FILE_READ_ERROR);
            }
            for (String account : accounts) {
                if (account.split(Constants.SEPARATOR)[0].equals(username)) {
                    throw new Exception(ErrorMessages.USER_EXISTS_ERROR);
                }
            }

            byte[] salt = CryptographyManager.generateSalt();
            String hashedPassword = CryptographyManager.hashPassword(password, salt);

            if (!DataFileController.createFile(Constants.USERS_DATA_PATH + File.separator + username + Constants.SUFFIX)) {
                throw new Exception(ErrorMessages.FILE_CREATE_ERROR + "\n" + ErrorMessages.CREATE_USER_ERROR);
            }
            // newline at the end caused problems with salt in hash, so I added one more SEPARATOR
            dataFileController.writeLine(username + Constants.SEPARATOR + hashedPassword + Constants.SEPARATOR + Base64.getEncoder().encodeToString(salt) + Constants.SEPARATOR);

            try (DataFileController userFile = new DataFileController(Constants.USERS_DATA_PATH + File.separator + username + Constants.SUFFIX)) {
                String header = "0" + Constants.SEPARATOR + "0" + Constants.SEPARATOR + "0";
                byte [] cipherKey = CryptographyManager.generateCipherKey(password, salt);
                String encryptedHeader = CryptographyManager.encrypt(header, cipherKey);
                userFile.writeLine(encryptedHeader);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        } catch (IOException e) {
            throw new Exception(ErrorMessages.FILE_READ_ERROR);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}

