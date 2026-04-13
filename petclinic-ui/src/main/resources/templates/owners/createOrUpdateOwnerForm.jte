@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import org.springframework.validation.BindingResult

@param OwnerDto owner
@param boolean isNew
@param BindingResult bindingResult

<!DOCTYPE html>
<html lang="en">
<head>
  <title>Owner</title>
</head>
<body>
<h2>Owner</h2>
@if(bindingResult != null && bindingResult.hasGlobalErrors())
  <div class="alert alert-danger">
    <ul>
    @for(var err : bindingResult.getGlobalErrors())
      <li>${err.getDefaultMessage()}</li>
    @endfor
    </ul>
  </div>
@endif
<form action="${isNew ? "/owners/new" : "/owners/" + owner.getEid() + "/edit"}" method="post">
  <div class="form-group has-feedback">
    <div>
      <label for="firstName">First Name</label>
      <input id="firstName" type="text" name="firstName" value="${owner.getFirstName()}" placeholder="First Name" required>
      @if(bindingResult != null && bindingResult.hasFieldErrors("firstName"))
        <div class="text-danger">${bindingResult.getFieldError("firstName").getDefaultMessage()}</div>
      @endif
    </div>

    <div>
      <label for="lastName">Last Name</label>
      <input id="lastName" type="text" name="lastName" value="${owner.getLastName()}" placeholder="Last Name" required>
      @if(bindingResult != null && bindingResult.hasFieldErrors("lastName"))
        <div class="text-danger">${bindingResult.getFieldError("lastName").getDefaultMessage()}</div>
      @endif
    </div>

    <div>
      <label for="address">Address</label>
      <input id="address" type="text" name="address" value="${owner.getAddress()}" placeholder="Address" required>
      @if(bindingResult != null && bindingResult.hasFieldErrors("address"))
        <div class="text-danger">${bindingResult.getFieldError("address").getDefaultMessage()}</div>
      @endif
    </div>

    <div>
      <label for="city">City</label>
      <input id="city" type="text" name="city" value="${owner.getCity()}" placeholder="City" required>
      @if(bindingResult != null && bindingResult.hasFieldErrors("city"))
        <div class="text-danger">${bindingResult.getFieldError("city").getDefaultMessage()}</div>
      @endif
    </div>

    <div>
      <label for="telephone">Telephone</label>
      <input id="telephone" type="text" name="telephone" value="${owner.getTelephone()}" placeholder="Telephone" required>
      @if(bindingResult != null && bindingResult.hasFieldErrors("telephone"))
        <div class="text-danger">${bindingResult.getFieldError("telephone").getDefaultMessage()}</div>
      @endif
    </div>
  </div>
  <div class="form-group">
    <div class="col-sm-offset-2 col-sm-10">
      <button class="btn btn-primary" type="submit">
        ${isNew ? "Add Owner" : "Update Owner"}
      </button>
    </div>
  </div>
</form>
</body>

</html>
