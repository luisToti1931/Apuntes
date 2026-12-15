from odoo import api, fields, models
from odoo.exceptions import ValidationError


class RespawnReservation(models.Model):
    _name = "respawn.reservation"
    _description = "Reserva de videojuego"

    name = fields.Char(string="Referencia", required=True)
    partner_id = fields.Many2one("res.partner", string="Cliente", required=True)
    game_id = fields.Many2one(
        "respawn.game", string="Videojuego", required=True, ondelete="restrict"
    )
    unit_price = fields.Float(string="Precio")
    state = fields.Selection(
        [("pending", "Pendiente"), ("delivered", "Entregada")],
        string="Estado",
        default="pending",
        required=True,
    )

    @api.onchange("game_id")
    def _onchange_game_id(self):
        for reservation in self:
            reservation.unit_price = reservation.game_id.price if reservation.game_id else 0.0

    @api.constrains("unit_price")
    def _check_unit_price(self):
        for reservation in self:
            if reservation.unit_price < 0:
                raise ValidationError("El precio de la reserva no puede ser negativo.")

    def action_deliver(self):
        for reservation in self:
            if reservation.state == "delivered":
                continue
            game = reservation.game_id
            if game.stock <= 0:
                raise ValidationError(
                    "No hay existencias de %s para entregar la reserva %s."
                    % (game.name, reservation.name)
                )
            game.stock -= 1
            reservation.state = "delivered"
        return True
