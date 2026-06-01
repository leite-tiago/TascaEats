package pt.ul.fc.css.tascaeats.web;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.tascaeats.service.AddressService;
import pt.ul.fc.css.tascaeats.web_dto.AddressResponse;
import pt.ul.fc.css.tascaeats.web_dto.CreateAddressRequest;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

  private final AddressService addressService;

  public AddressController(AddressService addressService) {
    this.addressService = addressService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public AddressResponse addAddress(@RequestBody CreateAddressRequest request) {
    return addressService.addAddress(request);
  }

  @GetMapping("/user/{userId}")
  public List<AddressResponse> listByUserId(@PathVariable Long userId) {
    return addressService.getAddressesByUserId(userId);
  }
}
