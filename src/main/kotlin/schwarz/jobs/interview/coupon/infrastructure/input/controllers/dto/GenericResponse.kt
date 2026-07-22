package schwarz.jobs.interview.coupon.infrastructure.input.controllers.dto

class GenericResponse : Response {

    constructor(status: Int, message: String, data: Any?) : super(status, message, data)

    constructor(message: String, data: Any?) : super(message, data)
}
