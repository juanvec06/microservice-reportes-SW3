package com.barbershop.juanvec06.microreportes.Controllers.controladorExcepciones.excepcionesPropias;

import com.barbershop.juanvec06.microreportes.Controllers.controladorExcepciones.estructuraExcepciones.CodigoError;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public abstract class GestionClientesRuntimeException extends RuntimeException {

  protected CodigoError codigoError;

  public abstract String formatException();
}
