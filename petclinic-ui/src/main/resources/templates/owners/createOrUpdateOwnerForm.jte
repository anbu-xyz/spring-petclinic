@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import org.springframework.validation.BindingResult

@param OwnerDto owner
@param BindingResult bindingResult = null

@template.fragments.layout(activeMenu = "owners", content = @`
    <h2>${Messages.get("owner")}</h2>
    <form class="form-horizontal" id="add-owner-form" method="post">
        <div class="form-group has-feedback">
            @template.fragments.inputField(label = Messages.get("firstName"), name = "firstName", type = "text", value = owner.getFirstName(), bindingResult = bindingResult)
            @template.fragments.inputField(label = Messages.get("lastName"), name = "lastName", type = "text", value = owner.getLastName(), bindingResult = bindingResult)
            @template.fragments.inputField(label = Messages.get("address"), name = "address", type = "text", value = owner.getAddress(), bindingResult = bindingResult)
            @template.fragments.inputField(label = Messages.get("city"), name = "city", type = "text", value = owner.getCity(), bindingResult = bindingResult)
            @template.fragments.inputField(label = Messages.get("telephone"), name = "telephone", type = "text", value = owner.getTelephone(), bindingResult = bindingResult)
        </div>
        <div class="form-group">
            <div class="col-sm-offset-2 col-sm-10">
                <button class="btn btn-primary" type="submit">${Messages.get(owner.isNew() ? "addOwner" : "updateOwner")}</button>
            </div>
        </div>
    </form>
`)
