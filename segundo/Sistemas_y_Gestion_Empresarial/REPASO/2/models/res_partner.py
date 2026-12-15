from odoo import fields, models


class ResPartner(models.Model):
    _inherit = "res.partner"

    game_reservation_ids = fields.One2many(
        "respawn.reservation", "partner_id", string="Reservas de videojuegos"
    )
