package pt.ul.fc.css.tascaeats.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.tascaeats.domain.Address;
import pt.ul.fc.css.tascaeats.domain.AppUser;
import pt.ul.fc.css.tascaeats.repository.AddressRepository;
import pt.ul.fc.css.tascaeats.repository.AppUserRepository;
import pt.ul.fc.css.tascaeats.services.NotFoundException;
import pt.ul.fc.css.tascaeats.web_dto.AddressResponse;
import pt.ul.fc.css.tascaeats.web_dto.CreateAddressRequest;

@Service
@Transactional
public class AddressService {

  private final AddressRepository addressRepository;
  private final AppUserRepository appUserRepository;

  public AddressService(AddressRepository addressRepository, AppUserRepository appUserRepository) {
    this.addressRepository = addressRepository;
    this.appUserRepository = appUserRepository;
  }

  public AddressResponse addAddress(CreateAddressRequest req) {
    AppUser user =
        appUserRepository
            .findById(req.userId())
            .orElseThrow(
                () -> new NotFoundException("Utilizador não encontrado com id: " + req.userId()));

    Address address = new Address(req.address(), req.city(), user);
    address = addressRepository.save(address);

    return toResponse(address);
  }

  @Transactional(readOnly = true)
  public List<AddressResponse> getAddressesByUserId(Long userId) {
    AppUser user =
        appUserRepository
            .findById(userId)
            .orElseThrow(
                () -> new NotFoundException("Utilizador não encontrado com id: " + userId));

    return addressRepository.findByUserId(userId).stream().map(this::toResponse).toList();
  }

  private AddressResponse toResponse(Address address) {
    return new AddressResponse(
        address.getId(), address.getAddress(), address.getCity(), address.getUser().getId());
  }
}
