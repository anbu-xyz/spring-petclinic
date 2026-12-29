@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import uk.anbu.spring.sample.petclinic.dto.PetDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import java.net.URLEncoder
@import java.nio.charset.StandardCharsets
@import java.util.List

@param List<OwnerDto> listOwners
@param int currentPage
@param int totalPages
@param String lastName

@template.fragments.layout(activeMenu = "owners", content = @`
    <h2>${Messages.get("owners")}</h2>
    <table id="owners" class="table table-striped">
        <thead>
        <tr>
            <th style="width: 150px;">${Messages.get("name")}</th>
            <th style="width: 200px;">${Messages.get("address")}</th>
            <th>${Messages.get("city")}</th>
            <th style="width: 120px">${Messages.get("telephone")}</th>
            <th>${Messages.get("pets")}</th>
        </tr>
        </thead>
        <tbody>
        @for(OwnerDto owner : listOwners)
            <tr>
                <td><a href="/owners/${owner.getEid()}">${owner.getFirstName()} ${owner.getLastName()}</a></td>
                <td>${owner.getAddress()}</td>
                <td>${owner.getCity()}</td>
                <td>${owner.getTelephone()}</td>
                <td>${String.join(", ", owner.getPets().stream().map(PetDto::getName).toList())}</td>
            </tr>
        @endfor
        </tbody>
    </table>
    @template.fragments.pagination(baseUrl = "/owners?lastName=" + URLEncoder.encode(lastName, StandardCharsets.UTF_8) + "&page=", currentPage = currentPage, totalPages = totalPages)
`)
