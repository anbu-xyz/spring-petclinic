@import uk.anbu.spring.sample.petclinic.dto.VetDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import java.util.List
@import java.util.Locale

@param List<VetDto> listVets
@param int currentPage
@param int totalPages
@param String message = null

@template.fragments.layout(activeMenu = "vets", content = @`
    <h2>${Messages.get("vets")}</h2>
    @template.fragments.flash(message = message, error = null)
    <table id="vets" class="table table-striped">
        <thead>
        <tr>
            <th>${Messages.get("name")}</th>
            <th>${Messages.get("specialties")}</th>
        </tr>
        </thead>
        <tbody>
        @for(VetDto vet : listVets)
            <tr>
                <td>${vet.getFirstName() + " " + vet.getLastName()}</td>
                <td>
                    @for(var specialty : vet.getSpecialities().stream().map(s -> s.code().toLowerCase(Locale.ROOT)).sorted().toList())
                        ${specialty}
                    @endfor
                    @if(vet.getSpecialities().isEmpty())
                        ${Messages.get("none")}
                    @endif
                </td>
            </tr>
        @endfor
        </tbody>
    </table>
    @template.fragments.pagination(baseUrl = "/vets.html?page=", currentPage = currentPage, totalPages = totalPages)
`)
