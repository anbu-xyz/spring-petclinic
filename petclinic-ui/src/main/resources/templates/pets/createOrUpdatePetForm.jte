@import uk.anbu.spring.sample.petclinic.dto.PetDto
@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import java.util.List

@import org.springframework.validation.BindingResult

@param PetDto pet
@param OwnerDto owner
@param List<String> types
@param boolean isNew
@param BindingResult bindingResult

<!DOCTYPE html>
<html>
<head>
    <title>Pet</title>
</head>
<body>
<h2>
    @if(isNew)
        New
    @endif
    Pet
</h2>
<form action="${isNew ? "/owners/" + owner.getEid() + "/pets/new" : "/owners/" + owner.getEid() + "/pets/" + pet.getEid() + "/edit"}"
      method="post">
    <input type="hidden" name="eid" value="${pet.getEid()}">
    @if(bindingResult != null && bindingResult.hasErrors())
        <div class="alert alert-danger">
            <strong>There were validation errors:</strong>
            <ul>
                @for(org.springframework.validation.ObjectError e : bindingResult.getAllErrors())
                    <li>${e.getDefaultMessage()}</li>
                @endfor
            </ul>
        </div>
    @endif

    <div class="form-group has-feedback">
        <div class="form-group">
            <label class="col-sm-2 control-label">Owner</label>
            <div class="col-sm-10">
                <span>${owner.getFirstName()} ${owner.getLastName()}</span>
            </div>
        </div>
        <div>
            <label for="name">Name</label>
            <input id="name" type="text" name="name" value="${pet.getName()}" placeholder="Name" required>
            @if(bindingResult != null && bindingResult.getFieldError("name") != null)
                <div class="text-danger">${bindingResult.getFieldError("name").getDefaultMessage() != null ? bindingResult.getFieldError("name").getDefaultMessage() : ""}</div>
            @endif
        </div>
        <div>
            <label for="birthDate">Birth Date</label>
            <input id="birthDate" type="date" name="birthDate" value="${pet.getBirthDate() != null ? pet.getBirthDate().toString() : ""}" required>
            @if(bindingResult != null && bindingResult.getFieldError("birthDate") != null)
                <div class="text-danger">${bindingResult.getFieldError("birthDate").getDefaultMessage() != null ? bindingResult.getFieldError("birthDate").getDefaultMessage() : ""}</div>
            @endif
        </div>
        <div>
            <label for="type">Type</label>
            <select id="type" name="type" required>
                @for(String type : types)
                    <option value="${type}" selected="${pet.getType() != null && pet.getType().toString().equals(type)}">${type}</option>
                @endfor
            </select>
            @if(bindingResult != null && bindingResult.getFieldError("type") != null)
                <div class="text-danger">${bindingResult.getFieldError("type").getDefaultMessage() != null ? bindingResult.getFieldError("type").getDefaultMessage() : ""}</div>
            @endif
        </div>
    </div>
    <div class="form-group">
        <div class="col-sm-offset-2 col-sm-10">
            <button class="btn btn-primary" type="submit">
                ${isNew ? "Add Pet" : "Update Pet"}
            </button>
        </div>
    </div>
</form>
</body>
</html>
