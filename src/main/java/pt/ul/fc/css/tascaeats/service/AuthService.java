package pt.ul.fc.css.tascaeats.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.LoginResponse;

/**
 * Serviço de autenticação (mock).
 *
 * Caso de uso A: "Login com autenticação — qualquer palavra-passe será aceite
 * contanto que o utilizador seja válido."
 */
@Service
@Transactional(readOnly = true)
public class AuthService {

    private final AppUserRepository appUserRepository;

    public AuthService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    /**
     * Autenticação mock: aceita qualquer password desde que o e-mail corresponda
     * a um utilizador ativo existente.
     *
     * @param email    e-mail do utilizador
     * @param password password (ignorada — mock)
     * @return dados de login do utilizador
     * @throws NotFoundException se o e-mail não existir
     */
    public LoginResponse loginMock(String email, String password) {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Utilizador não encontrado com o email: " + email));

        if (!user.isActive()) {
            throw new pt.ul.fc.css.tascaeats.services.BusinessException("Utilizador desativado: " + email);
        }

        return new LoginResponse(user.getId(), user.getName(), user.getRole(), "Login efetuado com sucesso");
    }
}
