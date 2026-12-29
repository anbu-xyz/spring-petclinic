@import uk.anbu.spring.sample.petclinic.dto.VetDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import org.springframework.validation.BindingResult
@import java.util.List
@import java.util.Locale

@param String title
@param List<String> specializations
@param VetDto vetDto = null
@param BindingResult bindingResult = null

@template.fragments.layout(activeMenu = "vets", content = @`
    <h2>${title}</h2>
    <form class="form-horizontal" method="post">
        <div class="form-group has-feedback">
            @template.fragments.inputField(label = Messages.get("firstName"), name = "firstName", type = "text", value = vetDto == null ? null : vetDto.getFirstName(), bindingResult = bindingResult)
            @template.fragments.inputField(label = Messages.get("lastName"), name = "lastName", type = "text", value = vetDto == null ? null : vetDto.getLastName(), bindingResult = bindingResult)
            @template.fragments.inputField(label = "Email", name = "email", type = "email", value = vetDto == null ? null : vetDto.getEmail(), bindingResult = bindingResult)
            @template.fragments.inputField(label = Messages.get("telephone"), name = "phone", type = "tel", value = vetDto == null ? null : vetDto.getPhone(), bindingResult = bindingResult)
            @template.fragments.inputField(label = "License Number", name = "licenseNumber", type = "text", value = vetDto == null ? null : vetDto.getLicenseNumber(), bindingResult = bindingResult)
            <div class="form-group">
                <label class="col-sm-2 control-label" for="specialities">${Messages.get("specialties")}</label>
                <div class="col-sm-10">
                    <select id="specialities" name="specialities" multiple required>
                        @for(String specialization : specializations)
                            <option value="${specialization}">${specialization.toLowerCase(Locale.ROOT)}</option>
                        @endfor
                    </select>
                    @if(bindingResult != null && bindingResult.hasFieldErrors("specialities"))
                        <span class="help-inline">${Messages.get(bindingResult.getFieldError("specialities"))}</span>
                    @endif
                </div>
            </div>
        </div>
        <div class="form-group">
            <div class="col-sm-offset-2 col-sm-10">
                <button class="btn btn-primary" type="submit">Submit</button>
            </div>
        </div>
    </form>
`)
