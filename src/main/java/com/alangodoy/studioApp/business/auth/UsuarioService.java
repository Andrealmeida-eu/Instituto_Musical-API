package com.alangodoy.studioApp.business.auth;


import com.alangodoy.studioApp.business.auth.converter.UsuarioConverter;
import com.alangodoy.studioApp.business.auth.dto.in.EnderecoRequestDTO;
import com.alangodoy.studioApp.business.auth.dto.in.MudancaSenhaRequest;
import com.alangodoy.studioApp.business.auth.dto.in.UsuarioRequestDTO;
import com.alangodoy.studioApp.business.auth.dto.out.EnderecoResponseDTO;
import com.alangodoy.studioApp.business.auth.dto.out.UsuarioResponseDTO;
import com.alangodoy.studioApp.infrastructure.enums.auth.Role;
import com.alangodoy.studioApp.infrastructure.exception.*;
import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Endereco;
import com.alangodoy.studioApp.infrastructure.infraAuth.entity.Usuario;
import com.alangodoy.studioApp.infrastructure.infraAuth.repository.EnderecoRepository;
import com.alangodoy.studioApp.infrastructure.infraAuth.repository.UsuarioRepository;
import com.alangodoy.studioApp.infrastructure.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioConverter usuarioConverter;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EnderecoRepository enderecoRepository;

    public UsuarioResponseDTO salvaUsuario(UsuarioRequestDTO usuarioDTO) {
        emailExiste(usuarioDTO.getEmail());

        Role role = usuarioDTO.getRole() != null ? usuarioDTO.getRole() : Role.CLIENTE;
        String senhaCodificada = passwordEncoder.encode(usuarioDTO.getSenha());

        Usuario usuario = usuarioConverter.paraUsuario(usuarioDTO);


        usuario.setRole(role);
        usuario.setSenha(senhaCodificada);

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        return usuarioConverter.paraUsuarioDTO(usuarioSalvo);
    }


    @PreAuthorize("hasRole('ADMIN')")
    public List<UsuarioResponseDTO> listarTodosUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(usuarioConverter::paraUsuarioDTO)
                .toList();
    }


    public void emailExiste(String email) {
        try {
            boolean existe = verificaEmailExistente(email);
            if (existe) {
                throw new ConflitException("Email já cadastrado" + email);
            }
        } catch (ConflitException e) {
            throw new ConflitException("Email já cadastrado" + e.getCause());
        }
    }

    public boolean verificaEmailExistente(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    public UsuarioResponseDTO buscarUsuarioPorEmail(String email) {
        try {
            return usuarioConverter.paraUsuarioDTO(
                    usuarioRepository.findByEmail(email)
                            .orElseThrow(
                                    () -> new ResourceNotFoundException("Email nao encontrado" + email)
                            )
            );
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Email nao encontrado " + email);
        }
    }


    @PreAuthorize("hasRole('ADMIN')")
    public void deletaUsuarioPorEmail(String email) {
        usuarioRepository.deleteByEmail(email);
    }

    public UsuarioResponseDTO atualizaDadosUsuario(String token, UsuarioRequestDTO dto) {


        String email = jwtUtil.extrairEmailToken(token.substring(7));

        dto.setSenha(dto.getSenha() != null ? passwordEncoder.encode(dto.getSenha()) : null);

        Usuario usuarioEntity = usuarioRepository.findByEmail(email).orElseThrow(() ->
                new ResourceNotFoundException("Email nao encontrado"));

        Usuario usuario = usuarioConverter.updatedUsuario(dto, usuarioEntity);

        return usuarioConverter.paraUsuarioDTO(usuarioRepository.save(usuario));


    }

    public EnderecoResponseDTO atualizaEndereco(Long idEndereco, EnderecoRequestDTO enderecoDTO) {
        Endereco entity = enderecoRepository.findById(idEndereco).orElseThrow(() ->
                new ResourceNotFoundException("Id nao encontrado" + idEndereco));

        Endereco endereco = usuarioConverter.updatedEndereco(enderecoDTO, entity);

        return usuarioConverter.paraEnderecoDTO(enderecoRepository.save(endereco));
    }



    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(usuarioConverter::paraUsuarioDTO)
                .toList();
    }


    public void mudarSenha(MudancaSenhaRequest mudancaSenhaDTO) {

        validarDadosMudancaSenha(mudancaSenhaDTO);


        Usuario usuario = usuarioRepository.findByEmail(mudancaSenhaDTO.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com email: " + mudancaSenhaDTO.getEmail()));


        if (!passwordEncoder.matches(mudancaSenhaDTO.getSenhaAtual(), usuario.getSenha())) {
            throw new SenhaIncorretaException("Senha atual incorreta");
        }


        if (passwordEncoder.matches(mudancaSenhaDTO.getNovaSenha(), usuario.getSenha())) {
            throw new NovaSenhaIgualAtualException("A nova senha não pode ser igual à senha atual");
        }


        String novaSenhaCodificada = passwordEncoder.encode(mudancaSenhaDTO.getNovaSenha());
        usuario.setSenha(novaSenhaCodificada);

        usuarioRepository.save(usuario);

    }

    private void validarDadosMudancaSenha(MudancaSenhaRequest mudancaSenhaDTO) {
        if (mudancaSenhaDTO.getEmail() == null || mudancaSenhaDTO.getEmail().trim().isEmpty()) {
            throw new DadosInvalidosException("Email é obrigatório");
        }

        if (mudancaSenhaDTO.getSenhaAtual() == null || mudancaSenhaDTO.getSenhaAtual().trim().isEmpty()) {
            throw new DadosInvalidosException("Senha atual é obrigatória");
        }

        if (mudancaSenhaDTO.getNovaSenha() == null || mudancaSenhaDTO.getNovaSenha().trim().isEmpty()) {
            throw new DadosInvalidosException("Nova senha é obrigatória");
        }

        if (mudancaSenhaDTO.getConfirmacaoNovaSenha() == null || mudancaSenhaDTO.getConfirmacaoNovaSenha().trim().isEmpty()) {
            throw new DadosInvalidosException("Confirmação da nova senha é obrigatória");
        }

        if (!mudancaSenhaDTO.getNovaSenha().equals(mudancaSenhaDTO.getConfirmacaoNovaSenha())) {
            throw new DadosInvalidosException("Nova senha e confirmação não coincidem");
        }

        // Validação de força da senha (opcional)
        validarForcaSenha(mudancaSenhaDTO.getNovaSenha());
    }

    private void validarForcaSenha(String senha) {
        if (senha.length() < 6) {
            throw new DadosInvalidosException("A senha deve ter pelo menos 6 caracteres");
        }

        // Adicione mais validações conforme necessário
        // Exemplo: pelo menos um número, uma letra maiúscula, etc.
    }
}
