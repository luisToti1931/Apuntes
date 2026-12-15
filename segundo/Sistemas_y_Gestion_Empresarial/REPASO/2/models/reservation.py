from odoo import api, fields, models
from odoo.exceptions import ValidationError


class RespawnReservation(models.Model):
    _name = "respawn.reservation"
    _description = "Reserva"

    name = fields.Char(string="Referencia", required=True)
    partner_id = fields.Many2one("res.partner", string="Cliente", required=True)
    game_id = fields.Many2one("respawn.game", string="Videojuego", required=True, ondelete="restrict")
    unit_price = fields.Float(string="Precio")
    state = fields.Selection(
        [("pending", "Pendiente"), ("delivered", "Entregada")],
        string="Estado", default="pending", required=True,
    )

    @api.onchange("game_id")
    def _onchange_game_id(self):
        self.unit_price = self.game_id.price

    @api.constrains("unit_price")
    def _check_unit_price(self):
        for reservation in self:
            if reservation.unit_price < 0:
                raise ValidationError("El precio no puede ser negativo")

    def action_deliver(self):
        for reservation in self:
            if reservation.state == "pending":
                if reservation.game_id.stock <= 0:
                    raise ValidationError("No quedan existencias de " + reservation.game_id.name)
                reservation.game_id.stock -= 1
                reservation.state = "delivered"
