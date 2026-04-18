package tn.gymrat.service;

import tn.gymrat.dao.AdminDao;
import tn.gymrat.exception.AuthException;
import tn.gymrat.util.HashUtil;
import tn.gymrat.util.Validator;

public class AuthService {
    private final AdminDao adminDao = new AdminDao();

    public void loginWithCode(String code) {
        Validator.notBlank(code, "Code confidentiel");
        String expected = adminDao.getCodeHash();
        if (expected == null) throw new AuthException("Code admin non initialisé dans la BD.");
        String inputHash = HashUtil.sha256(code.trim());
        if (!expected.equalsIgnoreCase(inputHash)) {
            throw new AuthException("Code incorrect.");
        }
    }

    public void changeCode(String oldCode, String newCode, String confirm) {
        Validator.notBlank(oldCode, "Ancien code");
        Validator.notBlank(newCode, "Nouveau code");
        Validator.notBlank(confirm, "Confirmation");
        if (!newCode.equals(confirm)) throw new AuthException("Confirmation incorrecte.");
        if (newCode.trim().length() < 4) throw new AuthException("Le code doit contenir au moins 4 caractères.");


        loginWithCode(oldCode);

        adminDao.updateCodeHash(HashUtil.sha256(newCode.trim()));
    }
}
