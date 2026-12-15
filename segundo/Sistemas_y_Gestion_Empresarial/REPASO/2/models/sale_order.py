from odoo import fields, models


class SaleOrder(models.Model):
    _inherit = "sale.order"

    game_reservation_id = fields.Many2one(
        "respawn.reservation", string="Reserva de videojuego"
    )
