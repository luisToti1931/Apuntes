from odoo import api, fields, models
from odoo.exceptions import ValidationError


class SaleOrder(models.Model):
    _inherit = "sale.order"

    game_reservation_id = fields.Many2one("respawn.reservation", string="Reserva de videojuego")
