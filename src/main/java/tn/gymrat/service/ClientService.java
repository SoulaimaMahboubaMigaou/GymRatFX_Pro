package tn.gymrat.service;

import tn.gymrat.dao.ClientDao;
import tn.gymrat.exception.ValidationException;
import tn.gymrat.model.Client;
import tn.gymrat.util.CodeGenerator;
import tn.gymrat.util.Validator;

import java.util.List;

public class ClientService {
    private final ClientDao dao = new ClientDao();

    public List<Client> loadAll() {
        return dao.findAll();
    }

    public Client create(String first, String last, String phone, String email) {
        Validator.notBlank(first, "Prénom");
        Validator.notBlank(last, "Nom");
        Validator.maxLen(first, 80, "Prénom");
        Validator.maxLen(last, 80, "Nom");

        String code;
        int tries = 0;
        do {
            if (tries++ > 10) throw new ValidationException("Impossible de générer un code unique, réessayez.");
            code = CodeGenerator.newClientCode();
        } while (dao.clientCodeExists(code));

        Client c = new Client();
        c.setClientCode(code);
        c.setFirstName(first.trim());
        c.setLastName(last.trim());
        c.setPhone(phone != null ? phone.trim() : null);
        c.setEmail(email != null ? email.trim() : null);

        dao.insert(c);
        return c;
    }

    public void update(Client c) {
        Validator.notBlank(c.getFirstName(), "Prénom");
        Validator.notBlank(c.getLastName(), "Nom");
        dao.update(c);
    }

    public void delete(Client c) {
        dao.delete(c.getId());
    }
}
