Feature: Store

  @CrearOrden
  Scenario Outline: Crear una orden en la tienda
    Given defino la URL base "https://petstore.swagger.io/v2"
    And genero un id aleatorio para la orden
    And preparo el body con cantidad <quantity>, estado "<status>" y complete <complete>
    When envío la petición POST a "/store/order"
    Then valido que el código de respuesta sea 200
    And valido que el body de respuesta contenga la orden creada
    And guardo el id de la orden creada

    Examples:
      | quantity | status | complete |
      | 1        | placed | true     |

  @ConsultarOrden
  Scenario: Consultar la orden creada
    Given tengo el id de la orden creada
    When envío la petición GET a "/store/order/{id}"
    Then valido que el código de respuesta sea 200
    And valido que el body de respuesta coincida con la orden creada