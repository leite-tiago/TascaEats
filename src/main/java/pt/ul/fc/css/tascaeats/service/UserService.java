package pt.ul.fc.css.tascaeats.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.domain.Address;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.services.BusinessException;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.repository.specification.UserSpecification;
import pt.ul.fc.css.tascaeats.web_dto.CreateUserRequest;
import pt.ul.fc.css.tascaeats.web_dto.UpdateUserRequest;
import pt.ul.fc.css.tascaeats.web_dto.UserResponse;
import pt.ul.fc.css.tascaeats.repository.AddressRepository;
import org.springframework.data.jpa.domain.Specification;

/**
 * Serviço para gestão de utilizadores.
 *
 * Casos de uso:
 * - B: Registo de utilizadores (Clientes, Administradores e Entregadores).
 * - C: Verificar, remover e atualizar utilizadores.
 */
@Service
@Transactional
public class UserService {

    private final AppUserRepository appUserRepository;
    private final AddressRepository addressRepository;

    public UserService(AppUserRepository appUserRepository, AddressRepository addressRepository) {
        this.appUserRepository = appUserRepository;
        this.addressRepository = addressRepository;
    }

    /**
     * Regista um novo utilizador.
     *
     * @param req dados do novo utilizador
     * @return resposta com os dados criados
     * @throws BusinessException se o e-mail já estiver em uso
     */
    public UserResponse create(CreateUserRequest req) {
        if (appUserRepository.emailExists(req.email())) {
            throw new BusinessException("Já existe um utilizador com o email: " + req.email());
        }

        AppUser user = new AppUser(req.name(), req.email(), req.address(), req.city(), req.role());
        user = appUserRepository.save(user);

        // Create the initial address entry so it appears in the cart
        Address initialAddr = new Address(req.address(), req.city(), user);
        addressRepository.save(initialAddr);
        
        return toResponse(user);
    }

    /**
     * Lista todos os utilizadores.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return appUserRepository.findAll().stream().map(this::toResponse).toList();
    }

    /**
     * Pesquisa avançada de utilizadores.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> search(String name, UserRole role, Integer minOrders, Integer minDeliveries) {
        Specification<AppUser> spec = Specification.where(UserSpecification.nameContains(name))
                .and(UserSpecification.hasRole(role))
                .and(UserSpecification.hasMinOrders(minOrders))
                .and(UserSpecification.hasMinDeliveries(minDeliveries));

        return appUserRepository.findAll(spec).stream().map(this::toResponse).toList();
    }

    /**
     * Procura um utilizador pelo seu ID.
     */
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        AppUser user = loadUser(id);
        return toResponse(user);
    }

    /**
     * Atualiza os dados de um utilizador existente.
     */
    public UserResponse update(Long id, UpdateUserRequest req) {
        AppUser user = loadUser(id);

        if (!user.getEmail().equalsIgnoreCase(req.email()) && appUserRepository.emailExists(req.email())) {
            throw new BusinessException("Já existe um utilizador com o email: " + req.email());
        }

        user.setName(req.name());
        user.setEmail(req.email());
        user.setAddress(req.address());
        user.setCity(req.city());
        user.setRole(req.role());
        user.setActive(req.active());
        user.setCourierAvailable(req.courierAvailable());

        user = appUserRepository.save(user);
        return toResponse(user);
    }

    /**
     * Remove um utilizador.
     */
    public void delete(Long id) {
        AppUser user = loadUser(id);
        user.setActive(false);
        appUserRepository.save(user);
    }

    /**
     * Carrega um utilizador pelo ID ou lança NotFoundException.
     */
    protected AppUser loadUser(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilizador não encontrado com id: " + id));
    }

    private UserResponse toResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getAddress(),
                user.getCity(), user.getRole(), user.isActive(), user.isCourierAvailable());
    }
}
